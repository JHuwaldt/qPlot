import jahuwaldt.io.FileUtils;
import jahuwaldt.js.datareader.ArrayParam;
import jahuwaldt.js.datareader.DataCase;
import jahuwaldt.js.datareader.DataReader;
import jahuwaldt.js.datareader.DataReaderFactory;
import jahuwaldt.js.datareader.DataSet;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.zip.GZIPInputStream;
import javax.measure.unit.Unit;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Helpers shared by the tests.
 */
final class ReaderTestSupport {

    private ReaderTestSupport() { }

    /** The folder holding the sample files (set by the ant test target). */
    static File sampleDir() {
        return new File(System.getProperty("test.sampleDir", "Sample Data"));
    }

    /** A file that was read and the reader that was chosen for it. */
    static final class Loaded {
        final DataReader reader;
        final DataSet set;

        Loaded(DataReader reader, DataSet set) {
            this.reader = reader;
            this.set = set;
        }

        DataCase firstCase() {
            return set.get(0);
        }
    }

    /** Read a file the way MainWindow does, including GZIP files and reader detection. */
    static Loaded readFile(File file) throws IOException {
        InputStream in = new FileInputStream(file);
        String path = file.getPath();
        if (FileUtils.isGZIPCompressed(file)) {
            in = new GZIPInputStream(in);
            if (path.endsWith(".gz"))
                path = path.substring(0, path.length() - 3);
        }
        try (BufferedInputStream input = new BufferedInputStream(in)) {
            DataReader reader = DataReaderFactory.getReader(input, path);
            List<DataSet> sets = reader.read(path, input);
            return new Loaded(reader, sets.get(0));
        }
    }

    static DataCase read(DataReader reader, String name, byte[] data) throws IOException {
        reader.setDefaultSetName(name);
        return reader.read(name, new ByteArrayInputStream(data)).get(0).get(0);
    }

    static byte[] write(DataReader writer, DataCase aCase) throws IOException {
        DataSet set = DataSet.newInstance("test");
        set.add(aCase);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writer.write(out, Collections.singletonList(set));
        return out.toByteArray();
    }

    static ArrayParam array(String name, Unit<?> unit, double... values) {
        return ArrayParam.valueOf(name, unit, values);
    }

    static ArrayParam array(DataCase aCase, int index) {
        return (ArrayParam)aCase.get(index);
    }

    static void assertArray(ArrayParam actual, String name, double... values) {
        assertEquals(name, actual.getName().toString());
        assertEquals(values.length, actual.size(), name + " length");
        for (int i = 0; i < values.length; ++i)
            assertSame(values[i], actual.getValue(i), name + "[" + i + "]");
    }

    /** Assert that two values are exactly equal (the sign of zero is ignored). */
    private static void assertSame(double expected, double actual, String what) {
        assertTrue(expected == actual || (Double.isNaN(expected) && Double.isNaN(actual)),
                what + ": expected " + expected + " but was " + actual);
    }

    /** Assert that two cases hold the same number of arrays with exactly the same values. */
    static void assertSameValues(DataCase expected, DataCase actual) {
        List<ArrayParam> a = expected.getAllArrays();
        List<ArrayParam> b = actual.getAllArrays();
        assertEquals(a.size(), b.size(), "array count");
        for (int i = 0; i < a.size(); ++i) {
            assertEquals(a.get(i).size(), b.get(i).size(), "length of " + a.get(i).getName());
            for (int j = 0; j < a.get(i).size(); ++j)
                assertSame(a.get(i).getValue(j), b.get(i).getValue(j), a.get(i).getName() + "[" + j + "]");
        }
    }
}

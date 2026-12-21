import jahuwaldt.js.datareader.DataCase;
import jahuwaldt.js.datareader.MatV4DataReader;
import jahuwaldt.js.datareader.MatV5DataReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.measure.unit.Unit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import us.hebi.matlab.mat.format.Mat5;
import us.hebi.matlab.mat.types.Matrix;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MATLAB V4 and V5 files.
 */
class MatDataReaderTest {

    /** A big-endian V4 header followed by the name "a" and the specified number of data bytes. */
    private static byte[] v4(int type, int rows, int cols, int nameLength, double[] data) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            for (int value : new int[]{type, rows, cols, 0, nameLength})
                out.writeInt(value);
            out.writeBytes("a\0");
            for (double value : data)
                out.writeDouble(value);
        }
        return bytes.toByteArray();
    }

    private static DataCase readV4(byte[] data) throws IOException {
        return ReaderTestSupport.read(new MatV4DataReader(), "t.mat", data);
    }

    /** The layout written by qPlot 1.3.5 and earlier: one parameter in each row. */
    @Test
    void v4MatrixIsSplitByRow() throws IOException {
        DataCase c = readV4(v4(1000, 2, 3, 2, new double[]{1, 10, 2, 20, 3, 30}));
        assertEquals(2, c.size());
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 0), "a1", 1, 2, 3);
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 1), "a2", 10, 20, 30);

        //  It must be possible to save it and read it back.
        DataCase back = readV4(ReaderTestSupport.write(new MatV4DataReader(), c));
        ReaderTestSupport.assertSameValues(c, back);
    }

    @Test
    void v4NamesSurviveSaving() throws IOException {
        DataCase c = DataCase.newInstance("c");
        c.add(ReaderTestSupport.array("\u03b1_\u00b0", Unit.ONE, 7, 8));
        c.add(ReaderTestSupport.array("", Unit.ONE, 9, 6));
        c.add(ReaderTestSupport.array("a.b", Unit.ONE, 1, 2));
        DataCase back = readV4(ReaderTestSupport.write(new MatV4DataReader(), c));
        ReaderTestSupport.assertArray(ReaderTestSupport.array(back, 0), "\u03b1_\u00b0", 7, 8);
        ReaderTestSupport.assertArray(ReaderTestSupport.array(back, 1), "var2", 9, 6);
        ReaderTestSupport.assertArray(ReaderTestSupport.array(back, 2), "a_b", 1, 2);
    }

    /** A corrupt or truncated header must be an IOException, not a memory error. */
    @ParameterizedTest
    @CsvSource({
        "2000000000, 1,     2",
        "70000,      70000, 2",
        "200000000,  1,     2",
        "100000000,  2,     2",
        "1,          1,     2000000000"})
    void v4RejectsBadHeaders(int rows, int cols, int nameLength) throws IOException {
        byte[] data = v4(1000, rows, cols, nameLength, new double[]{1, 2});
        assertThrows(IOException.class, () -> readV4(data));
    }

    private static File v5File(File dir, int size) throws IOException {
        Random random = new Random(1);
        Matrix m = Mat5.newMatrix(size, 1);
        for (int i = 0; i < size; ++i)
            m.setDouble(i, random.nextDouble());
        File file = new File(dir, "v5_" + size + ".mat");
        Mat5.writeToFile(Mat5.newMatFile().addArray("x", m), file);
        return file;
    }

    /** Files over 1 MB used to fail during format detection. */
    @Test
    void largeV5FileOpens(@TempDir File dir) throws IOException {
        File file = v5File(dir, 200000);
        assertTrue(file.length() > 1024000, "test file is too small");
        ReaderTestSupport.Loaded loaded = ReaderTestSupport.readFile(file);
        assertTrue(loaded.reader instanceof MatV5DataReader);
        assertEquals(200000, ReaderTestSupport.array(loaded.firstCase(), 0).size());
    }

    @Test
    void v5CanNotBeWritten() {
        assertFalse(new MatV5DataReader().canWriteData());
    }
}

import jahuwaldt.js.datareader.ArrayParam;
import jahuwaldt.js.datareader.DataCase;
import jahuwaldt.js.datareader.MatV4DataReader;
import jahuwaldt.js.datareader.TabDataReader;
import java.io.File;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Reads every sample data file and saves each one through the writable formats.
 */
class SampleFileTest {

    private static final String SAMPLES = "otis.op1.gz, OTISDataReader\n"
            + "otis_uncompressed.op1, OTISDataReader\n"
            + "post3d.dat, TabDataReader\n"
            + "post3d.dat.gz, TabDataReader\n"
            + "single_stage_MATV4.mat, MatV4DataReader\n"
            + "single_stage_MATV6.mat, MatV5DataReader\n"
            + "unit_test.txt, TabDataReader\n";

    private static DataCase load(String name) throws Exception {
        return ReaderTestSupport.readFile(new File(ReaderTestSupport.sampleDir(), name)).firstCase();
    }

    @ParameterizedTest
    @CsvSource(textBlock = SAMPLES)
    void sampleFileReads(String name, String readerClass) throws Exception {
        ReaderTestSupport.Loaded loaded = ReaderTestSupport.readFile(new File(ReaderTestSupport.sampleDir(), name));
        assertEquals(readerClass, loaded.reader.getClass().getSimpleName());

        List<ArrayParam> arrays = loaded.firstCase().getAllArrays();
        assertFalse(arrays.isEmpty());
        int length = arrays.get(0).size();
        assertTrue(length > 0);
        for (ArrayParam array : arrays)
            assertEquals(length, array.size(), array.getName().toString());
    }

    @ParameterizedTest
    @CsvSource(textBlock = SAMPLES)
    void sampleFileSurvivesMatV4(String name, String readerClass) throws Exception {
        DataCase original = load(name);
        byte[] saved = ReaderTestSupport.write(new MatV4DataReader(), original);
        ReaderTestSupport.assertSameValues(original,
                ReaderTestSupport.read(new MatV4DataReader(), "saved.mat", saved));
    }

    @ParameterizedTest
    @CsvSource(textBlock = SAMPLES)
    void sampleFileSurvivesTabText(String name, String readerClass) throws Exception {
        DataCase original = load(name);
        byte[] saved = ReaderTestSupport.write(new TabDataReader(), original);
        ReaderTestSupport.assertSameValues(original,
                ReaderTestSupport.read(new TabDataReader(), "saved.txt", saved));
    }
}

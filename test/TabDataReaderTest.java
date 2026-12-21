import jahuwaldt.js.datareader.DataCase;
import jahuwaldt.js.datareader.TabDataReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.measure.unit.NonSI;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Delimited text files: delimiters, units rows and comments.
 */
class TabDataReaderTest {

    private static DataCase read(String name, String text) throws IOException {
        return ReaderTestSupport.read(new TabDataReader(), name, text.getBytes(StandardCharsets.UTF_8));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "a.txt | x\\ty\\n1\\t2\\n3\\t4",
        "a.txt | x y\\n1 2\\n3 4",
        "a.csv | x,y\\n1,2\\n3,4",
        "a.CSV | x,y\\n1,2\\n3,4"})
    void readsDelimiters(String name, String text) throws IOException {
        DataCase c = read(name, text.replace("\\t", "\t").replace("\\n", "\n"));
        assertEquals(2, c.size());
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 0), "x", 1, 3);
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 1), "y", 2, 4);
    }

    @Test
    void skipsBlankLinesAndComments() throws IOException {
        DataCase c = read("a.txt", "# A comment\nx\ty\n\n1\t2  # trailing\n# another\n3\t4\n\n");
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 0), "x", 1, 3);
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 1), "y", 2, 4);
    }

    /** A units row entry of "nd" or "-" means non-dimensional, in any column. */
    @ParameterizedTest
    @ValueSource(strings = {"-\tft\t-", "nd\tft\tnd", "-\tft\tnd"})
    void readsNonDimensionalUnits(String unitsRow) throws IOException {
        DataCase c = read("a.txt", "a\tb\tc\n" + unitsRow + "\n1\t-2\t3\n4\t5\t-6\n");
        assertEquals(Unit.ONE, ReaderTestSupport.array(c, 0).getUnit());
        assertEquals(NonSI.FOOT, ReaderTestSupport.array(c, 1).getUnit());
        assertEquals(Unit.ONE, ReaderTestSupport.array(c, 2).getUnit());
        ReaderTestSupport.assertArray(ReaderTestSupport.array(c, 0), "a", 1, 4);
    }

    @Test
    void readsAlternateUnitSpellings() throws IOException {
        DataCase c = read("a.txt", "a\tb\tc\td\tf\n"
                + "msec\tft/sec\ts^-1\tlb-ft\tdeg\n"
                + "1\t2\t3\t4\t5\n");
        assertEquals(SI.MILLI(SI.SECOND), ReaderTestSupport.array(c, 0).getUnit());
        assertEquals(NonSI.FOOT.divide(SI.SECOND), ReaderTestSupport.array(c, 1).getUnit());
        assertEquals(SI.SECOND.inverse(), ReaderTestSupport.array(c, 2).getUnit());
        assertEquals(Unit.valueOf("lb*ft"), ReaderTestSupport.array(c, 3).getUnit());
        assertEquals(NonSI.DEGREE_ANGLE, ReaderTestSupport.array(c, 4).getUnit());
    }

    @Test
    void reportsUnknownUnit() {
        assertThrows(IOException.class, () -> read("a.txt", "a\tb\nfurlongz\tft\n1\t2\n"));
    }

    @Test
    void keepsUnitsWhenSaved() throws IOException {
        DataCase c = DataCase.newInstance("c");
        c.add(ReaderTestSupport.array("time", SI.SECOND, 0, 0.1, 1.0 / 3.0));
        c.add(ReaderTestSupport.array("alt", NonSI.FOOT, -1e-7, Math.PI, 1e22));
        byte[] saved = ReaderTestSupport.write(new TabDataReader(), c);
        DataCase back = ReaderTestSupport.read(new TabDataReader(), "a.txt", saved);
        ReaderTestSupport.assertSameValues(c, back);
        assertEquals(SI.SECOND, ReaderTestSupport.array(back, 0).getUnit());
        assertEquals(NonSI.FOOT, ReaderTestSupport.array(back, 1).getUnit());
    }
}

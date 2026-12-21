import jahuwaldt.js.datareader.DataCase;
import jahuwaldt.js.datareader.DataSet;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import javax.measure.unit.Unit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Plot definition files and deciding which cases can share a plot window.
 */
class PlotTest {

    private static PlotDefinitionList parse(String text) throws IOException {
        return new PlotDefinitionList(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"otis_plotdef.txt", "post3d_plotdef.dat"})
    void sampleDefinitionsLoad(String name) throws IOException {
        try (InputStream in = new FileInputStream(new File(ReaderTestSupport.sampleDir(), name))) {
            assertFalse(new PlotDefinitionList(in).isEmpty());
        }
    }

    @Test
    void readsFiveAndElevenColumns() throws IOException {
        PlotDefinitionList defs = parse("time,alt,Time (sec),Altitude (ft),Altitude\n\n"
                + "time,alt,Time,Altitude,Metric,,s,s,ft,m,linear\n");
        assertEquals(2, defs.size());
        assertEquals("time", defs.get(0).independentName);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "time,alt,Time,Altitude\n",                         //  Too few columns.
        "time,alt,Time,Altitude,Title,,s,ft,ft,m,linear\n"})      //  Incompatible units.
    void rejectsBadDefinitions(String text) {
        assertThrows(IOException.class, () -> parse(text));
    }

    private static DataCase aCase(String... names) {
        DataCase c = DataCase.newInstance("c");
        for (String name : names)
            c.add(ReaderTestSupport.array(name, Unit.ONE, 1, 2));
        return c;
    }

    @Test
    void onlyMatchingCasesShareAPlot() {
        DataSet same = DataSet.newInstance("s");
        same.add(aCase("x", "y"));
        same.add(aCase("x", "y"));
        assertEquals(0, PlotWindow.checkForMultiCaseCompatibility(same));

        for (DataCase other : new DataCase[]{aCase("x"), aCase("x", "z")}) {
            DataSet different = DataSet.newInstance("d");
            different.add(aCase("x", "y"));
            different.add(other);
            assertNotEquals(0, PlotWindow.checkForMultiCaseCompatibility(different));
        }
    }
}

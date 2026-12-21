import jahuwaldt.swing.MDIApplication;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Opens a main window and plots sample data. The windows need a display, so this is
 * skipped when there is none.
 */
class AppTest {

    @BeforeAll
    static void startApp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display");
        new AppGUI(ResourceBundle.getBundle("appStrings"));
        MDIApplication.setPreferences(new AppPreferences());
    }

    private static List<Window> plotWindows() {
        List<Window> list = new ArrayList<>();
        for (Window w : Window.getWindows())
            if (w instanceof PlotWindow && w.isDisplayable())
                list.add(w);
        return list;
    }

    private static void openAndPlot(String dataName, String defsName, Class<?> windowType) throws Exception {
        File data = new File(ReaderTestSupport.sampleDir(), dataName);
        File defs = defsName == null ? null : new File(ReaderTestSupport.sampleDir(), defsName);
        SwingUtilities.invokeAndWait(() -> {
            MainWindow main = null;
            try {
                main = MainWindow.newWindowFromDataFile(new Frame(),
                        new ArrayList<>(Collections.singletonList(data)), true, defs);
                List<Window> plots = plotWindows();
                assertEquals(1, plots.size());
                assertEquals(windowType, plots.get(0).getClass());
            } catch (NoSuchMethodException e) {
                throw new AssertionError("A menu or button handler is missing", e);
            } finally {
                plotWindows().forEach(Window::dispose);
                if (main != null)
                    main.dispose();
            }
        });
    }

    @Test
    void plotsData() throws Exception {
        openAndPlot("single_stage_MATV4.mat", null, PlotWindow.class);
    }

    @Test
    void plotsWithPlotDefinitions() throws Exception {
        openAndPlot("post3d.dat.gz", "post3d_plotdef.dat", PlotDefPlotWindow.class);
    }
}

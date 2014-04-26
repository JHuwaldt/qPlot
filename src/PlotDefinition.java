
/**
 * A container for plot definition data.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: September 3, 2011
 * @version April 25, 2014
 */
public class PlotDefinition {

    /**
     * The title of the plot.
     */
    public String title;
    
    /**
     * The independent variable name.
     */
    public String independentName;
    
    /**
     * The independent variable description.
     */
    public String independentDesc;
    
    /**
     * The dependent variable name.
     */
    public String dependentName;
    
    /**
     * The dependent variable description.
     */
    public String dependentDesc;

    /**
     * Creates a new instance of a PlotDefinition that defines the contents of a single
     * plot.
     *
     * @param title The title of the plot.
     * @param indepName The name of the independent variable.
     * @param indepDesc A description of the independent variable.
     * @param depName The name of the dependent variable.
     * @param depDesc A description of the dependent variable.
     */
    public PlotDefinition(String title, String indepName, String indepDesc, String depName, String depDesc) {
        this.title = title;
        independentName = indepName;
        independentDesc = indepDesc;
        dependentName = depName;
        dependentDesc = depDesc;
    }

    /**
     * Return a brief description of this plot definition in HTML format suitable for
     * display in a label or list cell.
     */
    public String getListLabel() {
        StringBuilder buf = new StringBuilder();
        buf.append("<html><center>");
        buf.append(dependentName);
        buf.append("<br>vs.<br>");
        buf.append(independentName);
        buf.append("</center></html>");
        return buf.toString();
    }
}

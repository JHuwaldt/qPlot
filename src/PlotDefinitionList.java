
import java.util.List;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.StringTokenizer;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.LineNumberReader;

/**
 * A list of PlotDefinition objects used to store user defined plots.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: September 3, 2011
 * @version April 25, 2014
 */
public class PlotDefinitionList extends AbstractList<PlotDefinition> {

    //	The delimiters to use to separate columns in the file.
    //	Use tab, and comma as delimiters.
    private static final String DELIMITERS = "\t,";
    
    //	The actual list of PlotDefinition objects stored.
    private final List<PlotDefinition> _defs = new ArrayList<PlotDefinition>();

    /**
     * Create a new instance of a plot definition list using the specified list of input
     * stream to a plot definition data file.
     *
     * @param plotDefsInput An input stream containing the plot definition data.
     */
    public PlotDefinitionList(InputStream plotDefsInput) throws IOException {

        //	Wrap the input stream in a line number reader.
        LineNumberReader reader = new LineNumberReader(new InputStreamReader(plotDefsInput));

        //	Start reading in the data
        String aLine;
        do {
            aLine = reader.readLine();
            //	Skip blank lines.
            if (aLine != null && !aLine.trim().equals("")) {

                //	Parse out the columns in this line.
                StringTokenizer tokenizer = new StringTokenizer(aLine, DELIMITERS);
                if (tokenizer.countTokens() != 5)
                    throw new IOException("Expected 5 plot definition parameters on line #" + reader.getLineNumber()
                            + ", but got " + tokenizer.countTokens() + ".");
                String indepName = tokenizer.nextToken();
                String depName = tokenizer.nextToken();
                String indepDesc = tokenizer.nextToken();
                String depDesc = tokenizer.nextToken();
                String title = tokenizer.nextToken();

                //	Store the values.
                PlotDefinition def = new PlotDefinition(title, indepName, indepDesc, depName, depDesc);
                _defs.add(def);
            }
        } while (aLine != null);

        //	Reached the end of the file.
    }

    /**
     * Returns the plot definition at the specified position in this list.
     *
     * @param index index of element to return.
     * @return the plot definition at the specified position in this list.
     * @throws IndexOutOfBoundsException if the given index is out of range (index < 0 ||
     *      index >= size()).
     */
    @Override
    public PlotDefinition get(int index) {
        return _defs.get(index);
    }

    /**
     * Return the number of plot definitions in this list.
     */
    @Override
    public int size() {
        return _defs.size();
    }
}

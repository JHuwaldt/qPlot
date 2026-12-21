/*
 *   MatV5DataReader  -- Translates DataSets containing ArrayParams to and from MatLab V5 files.
 *
 *   Copyright (C) 2008-2026, by Joseph A. Huwaldt.
 *   All rights reserved.
 *   
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 3 of the License, or (at your option) any later version.
 *   
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *   Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package jahuwaldt.js.datareader;

import jahuwaldt.io.FileUtils;
import jahuwaldt.swing.AppUtilities;
import java.awt.Frame;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import javax.measure.quantity.Dimensionless;
import javolution.util.FastTable;
import us.hebi.matlab.mat.format.Mat5;
import us.hebi.matlab.mat.format.Mat5File;
import us.hebi.matlab.mat.format.Mat5Reader;
import us.hebi.matlab.mat.types.*;

/**
 * This class translates data between a list of DataSet data structures and a stream
 * containing MatLab Level 5 file data. All the arrays must be the same length (in the
 * same case). Each array in the MatLab V5 file must be a 1D array with a specified name.
 *
 * <p>
 * Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt Date: September 7, 2008
 * @version December 21, 2026
 */
public class MatV5DataReader implements DataReader {

    //	The default name given to data sets.
    private CharSequence _defaultSetName = "MatLab";

    //  A brief description of the data read by this reader.
    private static final String DESCRIPTION = "MatLab V5 Data";

    //  The preferred file extension for files of this reader's type.
    public static final String EXTENSION = "mat";

    //  The number of bytes in a MatLab Level 5 file header.
    private static final int HEADER_SIZE = 128;

    /**
     * Returns a string representation of the object. This will return a brief description
     * of the format read by this reader.
     */
    @Override
    public String toString() {
        return DESCRIPTION;
    }

    /**
     * Returns the preferred file extension (not including the ".") for files of this
     * DataReader's type.
     */
    @Override
    public String getExtension() {
        return EXTENSION;
    }

    /**
     * Compares this object with the specified object for order based on the
     * <code>toString().compareTo(o.toString())</code> method. Returns a negative integer,
     * zero, or a positive integer as this object is less than, equal to, or greater than
     * the specified object.
     */
    @Override
    public int compareTo(DataReader o) {
        return this.toString().compareTo(o.toString());
    }

    /**
     * Method that determines if this reader can read data from the specified input
     * stream.
     *
     * @param pathName The path to the file to be read.
     * @param input    An input stream containing the data to be read. Any methods that
     *                 read from this stream must first set a mark and then reset back to
     *                 that mark before the method returns (even if it returns with an
     *                 exception).
     * @returns DataReader.NO if the file is not recognized or DataReader.MAYBE if the
     * appears to be readable.
     */
    @Override
    public int canReadData(String pathName, BufferedInputStream input) throws IOException {

        //	Only look at the file header.  The stream can only be reset if a limited
        //	amount of it is read here, so the whole file must not be parsed.
        byte[] header = new byte[HEADER_SIZE];
        int total = 0;
        input.mark(HEADER_SIZE);
        try {
            while (total < HEADER_SIZE) {
                int n = input.read(header, total, HEADER_SIZE - total);
                if (n < 0)
                    break;
                total += n;
            }

        } finally {
            //	Reset the buffer back to where it was before reading from it.
            input.reset();
        }

        return total == HEADER_SIZE && isMat5Header(header) ? MAYBE : NO;
    }

    /**
     * Returns true if the bytes are a MatLab Level 5 file header. The first 4 bytes of the
     * descriptive text are never zero (which tells it apart from a Level 4 file), and the
     * header ends with the version (0x0100) and an endian indicator.
     */
    private static boolean isMat5Header(byte[] header) {
        for (int i = 0; i < 4; ++i)
            if (header[i] == 0)
                return false;

        if (header[126] == 'I' && header[127] == 'M')   //  Little-endian.
            return header[124] == 0 && header[125] == 1;
        if (header[126] == 'M' && header[127] == 'I')   //  Big-endian.
            return header[124] == 1 && header[125] == 0;
        return false;
    }

    /**
     * Returns false. This class can not write data to a MatLab V5 formatted file stream
     * at this time.
     */
    @Override
    public boolean canWriteData() {
        return false;
    }

    /**
     * The MatLab V5 format can save only a single case of arrays of all the same length.
     *
     * @param parent Determines the Frame in which the dialog is displayed; if null, or if
     *               the parentComponent has no Frame, a default Frame is used.
     * @param data   The input data set that is to be selected for saving.
     * @return A list of DataSet objects containing the selected data to be saved. Could
     * return null if the user selects nothing.
     */
    @Override
    public List<DataSet> selectDataForSaving(Frame parent, List<DataSet> data) {

        if (data == null || data.size() < 1)
            return null;

        DataSet selected;

        if (data.size() == 1 && data.get(0).size() == 1)
            //  If there is just one case, save that.
            selected = data.get(0);

        else {
            //  If there is more than one case, 
            //	ask the user to select cases to export.
            SelectCasesDialog dialog = new SelectCasesDialog(parent, "Select a case to Export",
                    "Select a single case from the list below:", data, true, true);
            dialog.setLocation(AppUtilities.dialogPosition(dialog));
            dialog.setVisible(true);

            //	Retrieve the selected case.
            selected = (DataSet) dialog.getSelected();
            dialog.dispose();
        }
        if (selected == null || selected.size() < 1)
            return null;

        FastTable<DataSet> output = FastTable.newInstance();
        output.add(selected);

        return output;
    }

    /**
     * Method that sets the default set name to use for MatLab V5 array data sets.
     */
    @Override
    public void setDefaultSetName(CharSequence name) {
        _defaultSetName = name;
    }

    /**
     * Method that reads in MatLab V5 array data from the specified input stream and
     * returns that data as a list of {@link DataSet} objects (containing a single
     * {@link DataCase} containing an {@link ArrayParam} for each 1D array in the MatLab
     * V5 file).
     *
     * @param pathName The path to the file to be read.
     * @param input    An input stream containing the MatLab V5 file data.
     * @returns A list of {@link DataSet} objects that contains the data read in from the
     * specified stream (will contain a single data set which will contain a single case
     * containing ArrayParams for each 1D MatLab array found).
     * @throws IOException If there is a problem reading the specified stream.
     */
    @Override
    public List<DataSet> read(String pathName, InputStream input) throws IOException {

        //  Read in the Matlab file.
        Source src = Sources.wrapInputStream(input);
        Mat5Reader reader = Mat5.newReader(src).setEntryFilter(header -> header.getDimensions().length >= 1);
        MatFile mat = reader.readMat();

        //	Create a list to hold the arrays.
        FastTable<ArrayParam> arrParams = FastTable.newInstance();

        //  Loop over the entries in the mat file.
        for (Mat5File.Entry entry : mat.getEntries()) {
            String name = entry.getName();
            Array data = entry.getValue();

            // Only want Matrix types.
            if (data instanceof Matrix) {
                Matrix matrix = (Matrix) data;

                //  We only want 2D matricies (which includes 1D).
                if (matrix.getNumDimensions() == 2) {
                    int rows = matrix.getNumRows();
                    double[] doubleArray = new double[rows];
                    int cols = matrix.getNumCols();
                    if (cols == 1) {
                        // Only a single column.

                        //  Convert the Matrix to a Java array.
                        for (int i = 0; i < rows; ++i)
                            doubleArray[i] = matrix.getDouble(i);

                        //  Convert the Java array to an array parameter.
                        ArrayParam array = ArrayParam.valueOf(name, Dimensionless.UNIT, doubleArray);
                        arrParams.add(array);

                    } else {
                        // A 2D array, treat each column as a separate 1D array.

                        // Loop over each column.
                        for (int j = 0; j < cols; ++j) {

                            //  Convert the column to a Java array.
                            for (int i = 0; i < rows; ++i)
                                doubleArray[i] = matrix.getDouble(i, j);

                            //  Convert the Java array to an array parameter.
                            ArrayParam array = ArrayParam.valueOf(name + (j + 1), Dimensionless.UNIT, doubleArray);
                            arrParams.add(array);
                        }
                    }
                }
            }
        }

        //	MatLab files contain only a single case, so create that.
        String filename = FileUtils.getFileNameWithoutExtension(pathName);
        DataCase aCase = DataCase.newInstance(filename);

        aCase.addAll(arrParams);

        FastTable.recycle(arrParams);

        //	MatLab files contain only a single data set, so create that.
        DataSet set = DataSet.newInstance(_defaultSetName);

        //	Add the case to the set.
        set.add(aCase);

        //	Create an empty list to store DataSets into.
        FastTable<DataSet> dataSets = FastTable.newInstance();

        //	Add the set to the list of data sets being output.
        dataSets.add(set);

        return dataSets;
    }

    /**
     * Method that writes out the data stored in the specified {@link DataSet} object to the
     * specified output stream in MatLab V5 array format. Only the 1st case in the 1st data
     * set in the specified list is written out. Only arrays are written out. All arrays must
     * be the same length.
     *
     * @param output The output stream to which the data is to be written.
     * @param data   A list of {@link DataSet} objects containing data to be written out. Only
     *               the 1st case in the 1st data set in the list is written out.
     * @throws IOException If there is a problem writing to the specified stream.
     */
    @Override
    public void write(OutputStream output, List<DataSet> data) throws IOException {
        throw new IOException("This method has not yet been implemented");
    }

}

/*
 *   MatV4DataReader  -- Translates DataSets containing ArrayParams to and from MatLab V4 array files.
 *
 *   Copyright (C) 2008-2026 by Joseph A. Huwaldt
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
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.measure.quantity.Dimensionless;
import javolution.context.ArrayFactory;
import javolution.text.Text;
import javolution.util.FastTable;

/**
 * This class translates data between a list of DataSet data structures and a
 * stream containing MatLab V4 array file data. All the arrays must be the same
 * length (in the same case).
 * 
 * <p> A matrix with a single column is read as one parameter. A matrix with more than
 * one column is read with each <em>row</em> as a parameter, named with the matrix name
 * followed by the row number. This is the layout written by qPlot 1.3.5 and earlier.
 * Note that {@link MatV5DataReader} instead treats each <em>column</em> of a matrix as
 * a parameter. </p>
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: September 7, 2008
 * @version December 21, 2026
 */
public class MatV4DataReader implements DataReader {

	private static final boolean DEBUG = false;
	
	//	The default name given to data sets.
	private CharSequence _defaultSetName = "MatLab V4 Data";

	//  A brief description of the data read by this reader.
	private static final String DESCRIPTION = "MatLab V4 Array";
	
	//  The preferred file extension for files of this reader's type.
	public static final String EXTENSION = "mat";
	
	//	Codes used for precision types.
	private static final int DOUBLE=0, SINGLE=1, INTEGER=2, SHORT=3;
	
	//	Limits used to reject corrupt headers: the longest array name and the most
	//	bytes of data in one array (about the largest size of a Java array).
	private static final int MAX_NAME_LENGTH = 65536;
	private static final long MAX_DATA_SIZE = Integer.MAX_VALUE - 8;
	
	/**
	*  Returns a string representation of the object.  This will return a brief description of the format
	*  read by this reader.
	*/
    @Override
	public String toString() {
		return DESCRIPTION;
	}
	
	/**
	*  Returns the preferred file extension (not including the ".") for files of
	*  this DataReader's type.
	*/
    @Override
	public String getExtension() {
		return EXTENSION;
	}
	
	/**
	* Compares this object with the specified object for order based on the
	* <code>toString().compareTo(o.toString())</code> method. Returns a negative integer,
	* zero, or a positive integer as this object is less than, equal to, or
	* greater than the specified object.
	*/
    @Override
	public int compareTo(DataReader o) {
		return this.toString().compareTo(o.toString());
	}
	
	/**
	*  Method that determines if this reader can read data from the specified input stream.
	*
	*  @param  pathName The path to the file to be read.
	*  @param  input  An input stream containing the data to be read.  Any methods that
	*                 read from this stream must first set a mark and then reset back to
	*                 that mark before the method returns (even if it returns with an
	*                 exception).
	*  @returns DataReader.NO if the file is not recognized or DataReader.MAYBE if the
	*           appears to be readable.
	*/
    @Override
	public int canReadData(String pathName, BufferedInputStream input) throws IOException {

		int response = MAYBE;
		try {
			//	Check the format of the file.  If an exception is thrown, then
			//	we can't read the file.
			try {
				//	Mark the current place in the input stream so we can return to it when we are done.
				input.mark(5*4);	//	We will be reading in a 20 byte header (five 4-byte integers).
			
				//	Read in the header data, checking for validity.
				readHeaderData(input);
			
			} finally {
				//	Reset the buffer back to where it was before reading from it.
				input.reset();
			}
			
		} catch (Exception e) {
			response = NO;
		}
		
		return response;
	}
	
	/**
	*  Returns true.  This class can write data to a MatLab V4 formatted file stream.
	*/
    @Override
	public boolean canWriteData() {
		return true;
	}
	

	/**
	*  The MatLab V4 format can save only a single case of arrays of all the same length.
	*
	*  @param parent  Determines the Frame in  which the dialog is displayed; if null,
	*                 or if the parentComponent has no Frame, a default Frame is used.
	*  @param data    The input data set that is to be selected for saving.
	*  @return  A list of DataSet objects containing the selected data to be saved.
	*           Could return null if the user selects nothing.
	*/
    @Override
	public List<DataSet> selectDataForSaving(Frame parent, List<DataSet> data) {
	
		if (data == null || data.size() < 1)	return null;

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
			selected = (DataSet)dialog.getSelected();
			dialog.dispose();
		}
		if (selected == null || selected.size() < 1) return null;

		FastTable<DataSet> output = FastTable.newInstance();
		output.add(selected);

		return output;
	}
	
	
	/**
	*  Method that sets the default set name to use for
	*  MatLab V4 array data sets.
	*/
    @Override
	public void setDefaultSetName(CharSequence name) {
		_defaultSetName = name;
	}

	
	/**
	*  Method that reads in MatLab V4 array data
	*  from the specified input stream and returns that data as a list
	*  of {@link DataSet} objects (containing a single {@link DataCase} containing an
	*  {@link ArrayParam} for each column in the MatLab array).
	*
	*  @param  pathName The path to the file to be read.
	*  @param   input  An input stream containing the MatLab V4 array data.
	*  @returns A list of {@link DataSet} objects that contains the data read
	*           in from the specified stream (will contain a single data set
	*           which will contain a single case containing ArrayParams for
	*           each column in the MatLab 2D array).
	*  @throws IOException If there is a problem reading the specified stream.
	*/
    @Override
	public List<DataSet> read(String pathName, InputStream input) throws IOException {

        //	MatLab V4 files contain only a single data set, so create that.
        DataSet set = DataSet.newInstance(_defaultSetName);
        
        //	MatLab V4 files contain only a single case, so create that.
        String caseName = FileUtils.getFileNameWithoutExtension(pathName);
        DataCase aCase = DataCase.newInstance(caseName);

        //	Read matrices until the end of the file (the header is null there).
        for (HeaderData hd = readHeaderData(input); hd != null; hd = readHeaderData(input, true)) {

            //	Read in the array name.
            Text name = readArrayName(hd, input);

            //	Read in the data before creating any arrays sized from the header, so that
            //	a corrupt header can't use up all the memory.
            byte[] data = readArrayData(hd, input);

            //	Create a list of empty arrays that have the right sizes.
            FastTable<double[]> arrs = FastTable.newInstance();
            for (int i = 0; i < hd.mrows; ++i) {
                arrs.add(new double[hd.ncols]);
            }

            //	Translate the (always) 2D array from the MatLab file.
            readArray(hd, arrs, data);

            if (hd.ncols > 1) {
                // We have an array with multiple columns, assume each row is a parameter.
                // They are named after the matrix and numbered (see the class comments).
                
                //  Convert from simple arrays to ArrayParam instances.
                FastTable<ArrayParam> arrParams = FastTable.newInstance();
                for (int i = 0; i < hd.mrows; ++i) {
                    ArrayParam array = ArrayParam.valueOf(name.toString() + (i + 1), Dimensionless.UNIT, arrs.get(i));
                    arrParams.add(array);
                }

                //  Save all the ArrayParam objects.
                aCase.setName(name);
                aCase.addAll(arrParams);
                FastTable.recycle(arrParams);

            } else {
                //  We have only a single column of data: one named array only.
                
                //  Transpose the data into a single 1D array.
                double[] arr = new double[hd.mrows];
                for (int i=0; i < hd.mrows; ++i)
                    arr[i] = arrs.get(i)[0];
                
                //  Create an ArrayParam object.
                ArrayParam array = ArrayParam.valueOf(name, Dimensionless.UNIT, arr);
                
                //  Save all the single ArrayParam object.
                aCase.add(array);
            }
            
            FastTable.recycle(arrs);
        }

        //	Add the case to the set.
        set.add(aCase);

		//	Create an empty list to store DataSets into.
		FastTable<DataSet> dataSets = FastTable.newInstance();

        //	Add the set to the list of data sets being output.
        dataSets.add(set);
            
		return dataSets;
	}

	/**
	*  Method that writes out the data stored in the specified
	*  {@link DataSet} object to the specified output stream in MatLab V4 array format.
	*  Only the 1st case in the 1st data set in the specified list is written out since
	*  the MatLab V4 array format does not support multiple cases.  Only arrays are
	*  written out since the MatLab V4 array format does not support scalars or
	*  text notes.  All arrays must be the same length.
	*
	*  @param  output  The output stream to which the data is to be written.
	*  @param  data    A list of {@link DataSet} objects containing data to be written out.
	*                  Only the 1st case in the 1st data set in the list is written out.
	*  @throws IOException If there is a problem writing to the specified stream.
	*/
    @Override
	public void write( OutputStream output, List<DataSet> data ) throws IOException {
	
		if (data.size() < 1)	return;		//	No data to be written out.

		//	Get the 1st case in the 1st data set.  That's all the MatLab file can hold.
		DataSet set = data.get(0);
		DataCase aCase = set.get(0);
		
		//	Get a list of all the ArrayParam objects (since that's all the MatLab file can hold).
		List<ArrayParam> arrays = aCase.getAllArrays();
		if (arrays.size() < 1)	return;		//	No array data to be written out.
		
        //  Loop over all the arrays to be written out.
        int index = 0;
        for (ArrayParam array : arrays) {
            ++index;

            //	Create the header data.
            int mrows = array.size();
            Text name = Text.valueOf(array.getName());

            //	An array must have a name or the file can't be read back in.
            if (name.length() == 0)
                name = Text.valueOf("var" + index);

            //	Make sure there are no illegal characters in the name.
            name = name.replace(".", "_");

            HeaderData hd = new HeaderData();
            hd.byteOrder = ByteOrder.BIG_ENDIAN;	//	Java is always big-endian.
            hd.precision = DOUBLE;
            hd.mrows = mrows;
            hd.ncols = 1;
            byte[] nameBytes = name.toString().getBytes(StandardCharsets.UTF_8);
            hd.namelen = nameBytes.length + 1;

            //	Write out the header.
            writeHeaderData(output, hd);

            //	Write the array name.
            writeArrayName(output, nameBytes);

            //	Write out the array data.
            writeArray(output, array);
        }
	}


	/**
	*  Write out the 20 byte header data to the MatLab V4 output stream.  The header consists
	*  of five 4-byte integers that describe the contents of the file.
	*
	*  @param out  Output stream to the MatLab V4 file.
	*  @param hd   The header data to write out.
	*/
	private void writeHeaderData(OutputStream out, HeaderData hd) throws IOException {
	
		//	Create a byte buffer.
		int size = 5*4;
		byte[] bytes = ArrayFactory.BYTES_FACTORY.array(size);
		try {
			ByteBuffer buf = ByteBuffer.wrap(bytes);
			
			int type = 0;
			if (hd.byteOrder == ByteOrder.BIG_ENDIAN)	type += 1000;
			//	Data is always column-wise (type += 100*row-wise).
			type += 10*hd.precision;
			//	Data is always numeric (type += textual).
			
			//	Fill in the header data.
			buf.putInt(type);
			buf.putInt(hd.mrows);
			buf.putInt(hd.ncols);
			buf.putInt(0);				//	Only real data (no imaginary values).
			buf.putInt(hd.namelen);
			
			out.write(bytes, 0, size);
		
		} finally {
			ArrayFactory.BYTES_FACTORY.recycle(bytes);
		}
	}
	
	/**
	*  Write out the name of the array.
	*
	*  @param out  Output stream to the MatLab V4 file.
	*  @param name The encoded name of the array to be written out.
	*/
	private void writeArrayName(OutputStream output, byte[] name) throws IOException {
	
		//	Write out the name.
		output.write(name);
		
		//	Write out a terminating byte.
		output.write(0);
		
	}
	
	/**
	*  Write out the array of data to the output stream.
	*
	*  @param out  Output stream to the MatLab V4 file.
	*  @param array  The array to be written out.
	*/
	private void writeArray(OutputStream output, ArrayParam array) throws IOException {
		
		//	Get the number of rows (there is only 1 column).
		int mrows = array.size();
		
		//	Allocate a byte buffer for converting doubles to bytes.
		int size = mrows*8;
		byte[] bytes = ArrayFactory.BYTES_FACTORY.array(size);
		ByteBuffer byteBuf = ByteBuffer.wrap(bytes);
		
		//	View the byte buffer as a double buffer for convenience.
		DoubleBuffer buf = byteBuf.asDoubleBuffer();
		
		//	Conver the ArrayParam into a double array.
		double[] arr = ArrayFactory.DOUBLES_FACTORY.array(mrows);
        for (int j=0; j < mrows; ++j)
            arr[j] = array.getValue(j);
        
        try {
            //	Write out the data.
            buf.rewind();
            buf.put(arr, 0, mrows);
            output.write(bytes, 0, size);

		} finally {
			ArrayFactory.DOUBLES_FACTORY.recycle(arr);
			ArrayFactory.BYTES_FACTORY.recycle(bytes);
		}
	}

	
	/**
	*  Read in the 20 byte header data and check for valid numbers.  The header consists
	*  of five 4-byte integers that describe the contents of the file.
	*
	*  @param is  MatLab V4 binary formatted input stream.
	*  @return The header data extracted from the input stream.
	*/
	private HeaderData readHeaderData(InputStream is) throws IOException {
		return readHeaderData(is, false);
	}

	/**
	*  Read the specified number of bytes, looping over short reads.
	*  @return The number of bytes read, which is less than size only at the end of the stream.
	*/
	private static int readFully(InputStream is, byte[] bytes, int size) throws IOException {
		int total = 0;
		while (total < size) {
			int n = is.read(bytes, total, size - total);
			if (n < 0)	break;
			total += n;
		}
		return total;
	}

	private HeaderData readHeaderData(InputStream is, boolean eofOK) throws IOException {
	
		//	Create a header object.
		HeaderData hd = new HeaderData();
		
		//	Read in the 20 byte header.
		int size = 5*4;
		byte[] bytes = ArrayFactory.BYTES_FACTORY.array(size);
		int numRead = readFully(is, bytes, size);
		if (numRead == 0 && eofOK) {
			ArrayFactory.BYTES_FACTORY.recycle(bytes);
			return null;		//	Clean end of file, no more matrices.
		}
		if (numRead != size)	throw new IOException("Could not read the MatLab V4 file header.");
		
		//	Determine the byte order.
		if (bytes[2] == 0)
			hd.byteOrder = ByteOrder.LITTLE_ENDIAN;
		else
			hd.byteOrder = ByteOrder.BIG_ENDIAN;
		
		try {
			//	Create a byte buffer to read and translate the bytes.
			ByteBuffer buffer = ByteBuffer.wrap(bytes);
			buffer = buffer.order(hd.byteOrder);			//	The buffer will convert byte order if necessary.
		
			//	Read in the type codes.
			int type = buffer.getInt();
			if (hd.byteOrder == ByteOrder.BIG_ENDIAN) {
				if (type < 1000)
					throw new IOException("Unrecognized MatLab V4 type code.");
				type -= 1000;
			}
			
			//	The type code is MOPT: M = byte order (already removed), O = 0 for column-wise data,
			//	P = precision, T = 0 for numeric or 1 for text.
			int columnWise = (type/100) % 10;
			if (columnWise != 0)
				throw new IOException("Can only read column-wise data from MatLab V4 file.");
			
			//	What form is the data in (double, single, various integer types).
			hd.precision = (type/10) % 10;
			if (hd.precision < 0 || hd.precision > 3)
				throw new IOException("Unrecognized precision value in MatLab V4 file.  Must be 0, 1, 2, or 3.");
			
			//	Is the data numeric or textual?
			if (type % 10 != 0 || type >= 1000)
				throw new IOException("Can only read numeric data, not textual from MatLab V4 file.");
			
			//	Read in the number of rows.
			hd.mrows = buffer.getInt();
			if (hd.mrows <= 0)	throw new IOException("Bad number of rows in MatLab V4 file. Must be at least 1.");
			
			//	Read in the number of columns.
			hd.ncols = buffer.getInt();
			if (hd.ncols <= 0)	throw new IOException("Bad number of columns in MatLab V4 file. Must have at least 1.");
			
			//	Read in the imaginary number flag.
			int imagf = buffer.getInt();
			if (imagf != 0)	throw new IOException("Can not read imaginary numbers from MatLab V4 file.");
			
			hd.namelen = buffer.getInt();
			if (hd.namelen < 2 || hd.namelen > MAX_NAME_LENGTH)
				throw new IOException("Bad name length in MatLab V4 file.");
			
			//	Is the array too large to be read?  Divide to avoid overflow.
			if (hd.mrows > MAX_DATA_SIZE/wordSize(hd.precision)/hd.ncols)
				throw new IOException("Array is too large in MatLab V4 file.");
			
		} catch (BufferUnderflowException e) {
			//	Shouldn't be possible.
			e.printStackTrace();
			
		} finally {
			ArrayFactory.BYTES_FACTORY.recycle(bytes);
		}
		
		if (DEBUG) {
			System.out.println("hd.byteOrder = " + hd.byteOrder);
			System.out.println("hd.precision = " + hd.precision);
			System.out.println("hd.mrows = " + hd.mrows);
			System.out.println("hd.ncols = " + hd.ncols);
			System.out.println("hd.namelen = " + hd.namelen);
		}
		
		return hd;
	}
	
	
	/**
	*  Method that reads in the name of the array from the MatLab V4 file and
	*  returns it as a String.
	*
	*  @param hd  The header data extracted from the input stream.
	*  @param is  MatLab V4 binary formatted input stream.
	*  @return A String containing the name of the array in the file.
	*/
	private Text readArrayName(HeaderData hd, InputStream is) throws IOException {
		
		//	Read in the array name bytes.
		byte[] bytes = is.readNBytes(hd.namelen);
		if (bytes.length != hd.namelen)	throw new IOException("Could not read array name from MatLab V4 file.");
		
		//	The name ends at the first null byte.
		int length = 0;
		while (length < bytes.length && bytes[length] != 0)
			++length;
		String name = new String(bytes, 0, length, StandardCharsets.UTF_8);
		
		if (DEBUG) {
			System.out.println(" name = " + name.trim());
		}
		
		return Text.valueOf(name).trim();
	}
	
	/**
	*  Returns the number of bytes per data value for the specified precision code.
	*/
	private static int wordSize(int precision) {
		switch(precision) {
			case DOUBLE:	return 8;
			case SHORT:		return 2;
			default:		return 4;
		}
	}
	
	/**
	*  Reads in the bytes of an array of numbers from the MatLab V4 file.  The memory
	*  used grows with the amount of data actually present in the stream.
	*
	*  @param hd   The header data extracted from the input stream.
	*  @param is   MatLab V4 binary formatted input stream.
	*  @return The raw bytes of the array.
	*/
	private byte[] readArrayData(HeaderData hd, InputStream is) throws IOException {
	
		//	Determine the size (in bytes) of the array in the input stream.
		int size = wordSize(hd.precision)*hd.ncols*hd.mrows;
		
		if (DEBUG) {
			System.out.println(" size = " + size);
		}
		
		byte[] bytes = is.readNBytes(size);
		if (bytes.length != size)	throw new IOException("Unexpected end of file encountered in MatLab V4 file.");
		
		return bytes;
	}
	
	/**
	*  Translates the bytes of an array of numbers into a 2D array of double values.
	*
	*  @param hd    The header data extracted from the input stream.
	*  @param arrs  A list of arrays already sized to hold the data.
	*  @param bytes The raw bytes of the array.
	*/
	private void readArray(HeaderData hd, List<double[]> arrs, byte[] bytes) {
	
		//	Create a byte buffer to translate the bytes.
		ByteBuffer buffer = ByteBuffer.wrap(bytes);
		buffer = buffer.order(hd.byteOrder);			//	The buffer will convert byte order if necessary.
		
		//	Translate all the values from the byte buffer to an array of doubles.
		switch(hd.precision) {
			case DOUBLE:
				translateBytes(hd, arrs, buffer.asDoubleBuffer());
				break;
				
			case SINGLE:
				translateBytes(hd, arrs, buffer.asFloatBuffer());
				break;
				
			case INTEGER:
				translateBytes(hd, arrs, buffer.asIntBuffer());
				break;
				
			case SHORT:
				translateBytes(hd, arrs, buffer.asShortBuffer());
				break;
		}
		
	}
	
	
	/**
	*  Translate a ByteBuffer of doubles into an array of doubles.
	*/
	private void translateBytes(HeaderData hd, List<double[]> arrs, DoubleBuffer buffer) {
		
		//	Allocate memory for the double array.
		int mrows = hd.mrows;
		int ncols = hd.ncols;
		
		//	Translate the data from the buffer, transposing as we go.
		for (int i=0; i < ncols; ++i) {
			for (int j=0; j < mrows; ++j) {
				arrs.get(j)[i] = buffer.get();
			}
		}
		
	}
	
	/**
	*  Translate a ByteBuffer of floats into an array of doubles.
	*/
	private void translateBytes(HeaderData hd, List<double[]> arrs, FloatBuffer buffer) {
		
		//	Allocate memory for the double array.
		int mrows = hd.mrows;
		int ncols = hd.ncols;
		
		//	Translate the data from the buffer, transposing as we go.
		for (int i=0; i < ncols; ++i) {
			for (int j=0; j < mrows; ++j) {
				arrs.get(j)[i] = buffer.get();
			}
		}
		
	}
	
	/**
	*  Translate a ByteBuffer of integers into an array of doubles.
	*/
	private void translateBytes(HeaderData hd, List<double[]> arrs, IntBuffer buffer) {
		
		//	Allocate memory for the double array.
		int mrows = hd.mrows;
		int ncols = hd.ncols;
		
		//	Translate the data from the buffer, transposing as we go.
		for (int i=0; i < ncols; ++i) {
			for (int j=0; j < mrows; ++j) {
				arrs.get(j)[i] = buffer.get();
			}
		}
		
	}
	
	/**
	*  Translate a ByteBuffer of shorts into an array of doubles.
	*/
	private void translateBytes(HeaderData hd, List<double[]> arrs, ShortBuffer buffer) {
		
		//	Allocate memory for the double array.
		int mrows = hd.mrows;
		int ncols = hd.ncols;
		
		//	Translate the data from the buffer, transposing as we go.
		for (int i=0; i < ncols; ++i) {
			for (int j=0; j < mrows; ++j) {
				arrs.get(j)[i] = buffer.get();
			}
		}
		
	}
	
	
	/**
	*  Class that contains the header data for the MatLab V4 file.
	*/
	private class HeaderData {
		//	The byte order of the input stream.
		ByteOrder byteOrder;
		
		//	Precision of the data in the file (0=double, 1=single, 2 = int, 3 = short).
		int precision = DOUBLE;
		
		//	Number of rows in the array (this program interprets these as one 1D array parameter per row).
		int mrows;
		
		//	Number of columns in the array (this program interprets this as the elements in a 1D array).
		int ncols;
		
		//	Length of the array name + 1.
		int namelen;
	}

}




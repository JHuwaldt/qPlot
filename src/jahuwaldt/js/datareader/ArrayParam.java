/*
 *   ArrayParam  -- An array of point values in a case.
 *
 *   Copyright (C) 2003-2014 by Joseph A. Huwaldt
 *   All rights reserved.
 *   
 *   This library is free software; you can redistribute it and/or
 *   modify it under the terms of the GNU Lesser General Public
 *   License as published by the Free Software Foundation; either
 *   version 2 of the License, or (at your option) any later version.
 *   
 *   This library is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *   Library General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *  Or visit:  http://www.gnu.org/licenses/lgpl.html
 */
package jahuwaldt.js.datareader;

import java.util.Arrays;

import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;
import javax.measure.converter.UnitConverter;

import javolution.context.ArrayFactory;
import javolution.context.ObjectFactory;
import javolution.util.FastTable;

import org.jscience.mathematics.number.Float64;
import org.jscience.mathematics.vector.Float64Vector;

/**
 * An array of point values in a {@link DataCase case} or run.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: March 5, 2003
 * @version April 24, 2014
 */
public class ArrayParam extends UnitParameter {

	//	The number of elements in the array (the size of the array).
	int _numElements = 0;
	
	//	The array of points in current units.
	private double[] _values;


	/**
	*  Resets the internal state of this object to its default values.
	*/
    @Override
	protected void reset() {
		super.reset();
		ArrayFactory.DOUBLES_FACTORY.recycle(_values);
		_values = null;
		_numElements = 0;
	}
	
	/**
	*  Recycles a parameter instance immediately (on the stack when executing in a StackContext).
	*/
	public static void recycle(ArrayParam instance) {
		FACTORY.recycle(instance);
	}
	
	/**
	*  Do not allow the default constructor to be used except by subclasses.
	*/
	protected ArrayParam() {}
	

	/**
	*  Construct an array with the specified name and units and no data.
	*/
	public static ArrayParam valueOf(CharSequence name, Unit<?> units, int size) {
		ArrayParam param = ArrayParam.newInstance(name);
		param.changeUnits(units);
		
		param._numElements = size;
		param._values = ArrayFactory.DOUBLES_FACTORY.array( size );
		Arrays.fill(param._values, 0);
		
		return param;
	}

	/**
	*  Construct an array with the specified name, array of values and units
	*  (name and units may be null).
	*/
	public static ArrayParam valueOf(CharSequence name, Unit<?> units, double[] values) {
		
		ArrayParam param = ArrayParam.newInstance(name);
		param.changeUnits(units);
		param._numElements = values.length;
		
		//	Defensively copy the supplied array.
		param._values = ArrayFactory.DOUBLES_FACTORY.array(values.length);
		System.arraycopy(values, 0, param._values, 0, values.length);
		
		return param;
	}

	/**
	*  Change the units currently associated with this parameter
	*  <strong>while converting</strong> any values associated with this parameter
	*  to the new units.
	*/
    @Override
	public void setUnits(Unit<?> units) throws ConversionException {
		Unit<?> oldUnits = getUnits();
		super.setUnits(units);

		//	Convert the values from the old units to the new units.
		if (oldUnits != null && units != null) {
			int length = _numElements;
			UnitConverter cvtr = oldUnits.getConverterTo(units);
			for (int i=0; i < length; ++i) {
				_values[i] = cvtr.convert(_values[i]);
			}
		}
	}

	/**
	*  Return the number of elements in this array.
	*/
	public int size() {
		return _numElements;
	}

	/**
	*  Return the value of a point in the array in reference SI units.
	*
	*  @param idx  Index to the point in the array to be returned.
	*  @throws IndexOutOfBoundsException if (index < 0) || (index >= size())
	*/
	public double getValueSI(int idx) {
		if (idx >= _numElements)
			throw new IndexOutOfBoundsException("index: " + idx + ", size() = " + _numElements);
		
		if (getUnits() != null)
			return getUnits().toStandardUnit().convert(_values[idx]);
		else
			return _values[idx];
	}

	/**
	*  Return the value of a point in the array in the current units.
	*
	*  @param idx  Index to the point in the array to be returned.
	*  @throws IndexOutOfBoundsException if (index < 0) || (index > size())
	*/
	public double getValue(int idx) {
		if (idx >= _numElements)
			throw new IndexOutOfBoundsException("index: " + idx + ", size() = " + _numElements);
		
		return _values[idx];
	}
	
	/**
	*  Change a point value in this array, in reference SI units.
	*
	*  @param idx  Index to the point in the array to be changed.
	*  @throws IndexOutOfBoundsException if (index < 0) || (index > size())
	*/
	public void setValueSI(int idx, double value) {
		if (idx >= _numElements)
			throw new IndexOutOfBoundsException("index: " + idx + ", size() = " + _numElements);
		
		if (getUnits() != null)
			value = getUnits().toStandardUnit().inverse().convert(value);
		_values[idx] = value;
	}

	/**
	*  Change a point value in this array, in current units.
	*
	*  @param idx  Index to the point in the array to be changed.
	*  @throws IndexOutOfBoundsException if (index < 0) || (index > size())
	*/
	public void setValue(int idx, double value) {
		if (idx >= _numElements)
			throw new IndexOutOfBoundsException("index: " + idx + ", size() = " + _numElements);
		
		_values[idx] = value;
	}

	/**
	*  Return the list of values, in reference SI units.
	*  Could return null if there is no data.
	*/
	public Float64Vector getValuesSI() {
		if (_values != null) {

			FastTable<Float64> newValues = FastTable.newInstance();
			UnitConverter cvtr = UnitConverter.IDENTITY;
			
			Unit<?> units = getUnits();
			if (units != null) 
				cvtr = units.toStandardUnit();
						
			int length = _numElements;
			for (int i=0; i < length; ++i)
				newValues.add( Float64.valueOf(cvtr.convert(_values[i])) );
			
			Float64Vector vector = Float64Vector.valueOf(newValues);
			FastTable.recycle(newValues);
			
			return vector;
			
		} else
			return null;
	}

	/**
	*  Return the list of values, in current units.
	*  Could return null if there is no data.
	*/
	public Float64Vector getValues() {
		if (_values != null) {
			FastTable<Float64> newValues = FastTable.newInstance();
			
			int length = _numElements;
			for (int i=0; i < length; ++i) 
				newValues.add( Float64.valueOf(_values[i]) );
			
			Float64Vector vector = Float64Vector.valueOf(newValues);
			FastTable.recycle(newValues);
			
			return vector;
			
		} else
			return null;
	}
	
	/**
	*  Change the array stored in this parameter to contain the values,
	*  in reference SI units, in the specified vector.
	*
	*  @param  values  The vector of values, in SI units, to fill into this array.  May not be <code>null</code>.
	*  @throws IndexOutOfBoundsException if the input vector is not the same length as
	*          this array.
	*/
	public void setValuesSI(Float64Vector values) {
		if (values == null)
			throw new NullPointerException("input vector must not be null");
			
		UnitConverter cvtr = UnitConverter.IDENTITY;
		
		Unit<?> units = getUnits();
		if (units != null)
			cvtr = units.toStandardUnit().inverse();
		
		int length = _numElements;
		if (length != values.getDimension())
			throw new IndexOutOfBoundsException("values must have same length as this array");
		
		for (int i=0; i < length; ++i)
			_values[i] = cvtr.convert(values.getValue(i));
	}
	
	/**
	*  Change the array stored in this parameter to contain the values,
	*  in current units, in the specified vector.
	*
	*  @param  values  The vector of values, in current units, to fill into this array.  May not be <code>null</code>.
	*  @throws IndexOutOfBoundsException if the input vector is not the same length as
	*          this array.
	*/
	public void setValues(Float64Vector values) {
		if (values == null)
			throw new NullPointerException("input vector must not be null");
			
		int length = _numElements;
		if (length != values.getDimension())
			throw new IndexOutOfBoundsException("values must have same length as this array");
		
		for (int i=0; i < length; ++i)
			_values[i] = values.getValue(i);
	}

	/**
	* Returns a copy of this ArrayParam instance
	* {@link javolution.context.AllocatorContext allocated}
	* by the calling thread (possibly on the stack).
	*
	* @return an identical and independent copy of this parameter.
	*/
	public ArrayParam copy() {
		return copyOf(this);
	}
    
	/**
	*  Replaces the data stored in this parameter with the data stored in
	*  the specified parameter.
	*
	*  @param newData  The new parameter to replace the contents of this one with.
	*  @throws ClassCastException if the input parameter does not match the type of this parameter.
	*/
    @Override
	public void replaceWith(DataParam newData) throws ClassCastException {
		ArrayParam param = (ArrayParam)newData;
		
		this.setValues(param.getValues());
		this.changeUnits(param.getUnits());
	}
	
	/**
	*  Method that sorts the values in this array in ascending numerical order.
	*/
	public void sort() {
		Arrays.sort(_values);
	}

	/**
 	* Compares the specified object with this parameter for strict equality
	* same value, same units, same name, same user data.
	*
 	* @param  obj the object to compare with.
 	* @return <code>true</code> if this parameter is identical to that
 	* 		parameter; <code>false</code> otherwise.
	*/
    @Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if ((obj == null) || (obj.getClass() != this.getClass()))
			return false;
		
		ArrayParam that = (ArrayParam)obj;
		if (this._numElements != that._numElements)
			return false;
		else if (!Arrays.equals(this._values,that._values))
			return false;
		
		return super.equals(obj);
	}

	/**
 	* Returns the hash code for this <code>ArrayParam</code>.
 	* 
 	* @return the hash code value.
 	*/
    @Override
	public int hashCode() {
		int hash = super.hashCode();
		
		hash = hash*31 + _numElements;
		hash = hash*31 + Arrays.hashCode(_values);
		
		return hash;
	}

	//////////////////////
	// Factory Creation //
	//////////////////////

	/**
	*  Returns a new, preallocated or recycled <code>ArrayParam</code>
	*  instance (on the stack when executing in a <code>StackContext</code>)
	*  with the specified name, no units, and no values.
	*
	*  @param  name    The name to be assigned to this parameter (may not be <code>null</code>).
	*/
	public static ArrayParam newInstance(CharSequence name) {
		ArrayParam o = FACTORY.object();
		o._numElements = 0;
		try {
			o.setName(name);
		} catch (NullPointerException e) {
			FACTORY.recycle(o);
			throw e;
		}
		return o;
	}

	private static final ObjectFactory<ArrayParam> FACTORY = new ObjectFactory<ArrayParam>() {
		@Override
		protected ArrayParam create() {
			return new ArrayParam();
		}
        @Override
        protected void cleanup(ArrayParam obj) {
            obj.reset();
        }
	};

    private static ArrayParam copyOf(ArrayParam orig) {
		ArrayParam param = ArrayParam.newInstance(orig.getName());
		param.changeUnits(orig.getUnits());
        int length = orig._numElements;
		param._numElements = length;
		param._values = ArrayFactory.DOUBLES_FACTORY.array(length);
		System.arraycopy(orig._values, 0, param._values, 0, length);
        return param;
    }
}

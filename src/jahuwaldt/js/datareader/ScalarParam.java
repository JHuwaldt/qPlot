/*
 *   ScalarParam  -- A parameter that contains a single scalar value.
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

import jahuwaldt.js.param.Parameter;
import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;
import javolution.context.ObjectFactory;
import javolution.text.Text;

/**
 * A class that represents a scalar data value in a case.
 * 
 * <p> Modified by: Joseph A. Huwaldt </p>
 * 
 * @author Joseph A. Huwaldt Date: March 5, 2003
 * @version April 24, 2014
 */
public class ScalarParam extends UnitParameter {

    //	The value of the parameter in current units.
    private double _value = 0;

    //////////////////////
    // Factory Creation //
    //////////////////////
    /**
     * Returns a new, preallocated or recycled
     * <code>ScalarParam</code> instance (on the stack when executing in a
     * <code>StackContext</code>) with the specified name, no units, and a value of 0.
     *
     * @param name The name to be assigned to this parameter (may not
     * be <code>null</code>).
     */
    public static ScalarParam newInstance(CharSequence name) {
        ScalarParam o = FACTORY.object();
        try {
            o.setName(name);
        } catch (NullPointerException e) {
            FACTORY.recycle(o);
            throw e;
        }
        return o;
    }
    private static final ObjectFactory<ScalarParam> FACTORY = new ObjectFactory<ScalarParam>() {
        @Override
        protected ScalarParam create() {
            return new ScalarParam();
        }

        @Override
        protected void cleanup(ScalarParam obj) {
            obj.reset();
        }
    };

    /**
     * Resets the internal state of this object to its default values.
     */
    @Override
    protected void reset() {
        super.reset();
        _value = 0;
    }

    /**
     * Recycles a parameter instance immediately (on the stack when executing in a
     * StackContext).
     */
    public static void recycle(ScalarParam instance) {
        FACTORY.recycle(instance);
    }

    /**
     * Do not allow the default constructor to be used except by subclasses.
     */
    protected ScalarParam() {
    }

    /**
     * Returns a scalar with the specified name, value and units (units may be
     * <code>null</code> for no units).
     */
    public static ScalarParam valueOf(CharSequence name, Unit<?> units, double value) {

        ScalarParam param = ScalarParam.newInstance(name);
        param.changeUnits(units);
        param._value = value;

        return param;
    }

    /**
     * Change the units currently associated with this parameter <strong>while
     * converting</strong> any values associated with this parameter to the new units.
     */
    @Override
    public void setUnits(Unit<?> units) throws ConversionException {
        Unit<?> oldUnits = getUnits();
        super.setUnits(units);

        //	Convert the value from the old units to the new units.
        if (oldUnits != null && units != null) {
            _value = oldUnits.getConverterTo(units).convert(_value);
        }

    }

    /**
     * Return the value of this scalar in reference SI units.
     */
    public double getValueSI() {
        if (getUnits() != null)
            return getUnits().toStandardUnit().convert(_value);
        else
            return _value;
    }

    /**
     * Return the value of the scalar in the current units.
     */
    public double getValue() {
        return _value;
    }

    /**
     * Change the value, in reference SI units, stored in this parameter.
     */
    public void setValueSI(double value) {
        if (getUnits() != null)
            _value = getUnits().toStandardUnit().inverse().convert(value);
        else
            _value = value;
    }

    /**
     * Change the value, in current units, stored in this parameter.
     */
    public void setValue(double value) {
        _value = value;
    }

    /**
     * Replaces the data stored in this parameter with the data stored in the specified
     * parameter.
     *
     * @param newData The new parameter to replace the contents of this one with.
     * @throws ClassCastException if the input parameter does not match the type of this
     * parameter.
     */
    @Override
    public void replaceWith(DataParam newData) throws ClassCastException {
        ScalarParam param = (ScalarParam) newData;
        this.setValue(param.getValue());
        this.changeUnits(param.getUnits());
    }

    /**
     * Compares the specified object with this parameter for strict equality same value,
     * same units, same name, same user data.
     *
     * @param obj the object to compare with.
     * @return <code>true</code> if this parameter is identical to that parameter;
     * <code>false</code> otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if ((obj == null) || (obj.getClass() != this.getClass()))
            return false;

        ScalarParam that = (ScalarParam) obj;
        if (this._value != that._value)
            return false;

        return super.equals(obj);
    }

    /**
     * Returns the hash code for this
     * <code>UnitParameter</code>.
     *
     * @return the hash code value.
     */
    @Override
    public int hashCode() {
        int hash = 7;

        long bits = Double.doubleToLongBits(_value);
        int var_code = (int) (bits ^ (bits >>> 32));
        hash = hash * 31 + var_code;
        hash = hash * 31 + super.hashCode();

        return hash;
    }

    /**
     * Create a Text representation of this parameter which consists of the parameter's
     * name, value and unit.
     */
    @Override
    public Text toText() {
        Parameter<?> param = Parameter.valueOf(_value, getUnits());
        return param.toText();
    }

    /**
     * Create a string representation of this parameter which consists of the parameter's
     * name + value + units.
     */
    @Override
    public String toString() {
        return toText().toString();
    }
}

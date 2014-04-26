/*
 *   UnitParameter  -- Any parameter that has units associated with it.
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

import javax.measure.unit.Unit;
import javax.measure.converter.ConversionException;

/**
 * A class that represents a parameter in a case that has units associated with it.
 *
 * <p> Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt Date: March 5, 2003
 * @version April 24, 2014
 */
public abstract class UnitParameter extends DataParam {

    //	The units of the parameter.
    private Unit<?> _units;

    /**
     * Construct a parameter with no name or units.
     */
    protected UnitParameter() { }

	/**
	*  Return the units currently associated with this parameter.
	*  Could return <code>null</code> if there are no units.
	*/
	public Unit<?> getUnits() {
        return _units;
    }

    /**
     * Change the units currently associated with this parameter <strong>while
     * converting</strong> any values associated with this parameter to the new units.
     *
     * @see #changeUnits
     */
    public void setUnits(Unit<?> units) throws ConversionException {

        if (units == null || _units == null || _units.isCompatible(units)) {
            _units = units;

        } else
            throw new ConversionException(_units.toString() + " to "
                    + units.toString());

    }

    /**
     * Change the units currently associated with this parameter <strong>without</strong>
     * converting any values to the new units.
     *
     * @see #setUnits
     */
    public void changeUnits(Unit<?> units) {
        _units = units;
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

        UnitParameter that = (UnitParameter) obj;
        if (this._units == null) {
            if (that._units != null)
                return false;
        } else if (!this._units.equals(that._units))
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

        if (_units != null)
            hash = hash * 31 + _units.hashCode();
        hash = hash * 31 + super.hashCode();

        return hash;
    }

    /**
     * Resets the internal state of this object to its default values.
     */
    @Override
    protected void reset() {
        super.reset();
        _units = null;
    }
}

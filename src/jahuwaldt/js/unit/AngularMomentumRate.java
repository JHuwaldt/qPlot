/*
 *  Angular Momentum Rate  -- The quantify of rate of change of angular momentum.
 *
 *  Copyright (C) 2017-1028, Joseph A. Huwaldt.
 *  All rights reserved.
 *
 *  This library is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU Lesser General Public License
 *  as published by the Free Software Foundation; either version 3
 *  of the License, or (at your option) any later version.
 *  
 *  This library is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package jahuwaldt.js.unit;

import javax.measure.quantity.Quantity;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;

/**
 * This interface represents the quantity of rate of change of angular momentum.
 * The system unit for this quantity is "kg*m^2/sec^2" (kilogram meter squared per second
 * squared).
 *
 * <p> Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt, Date: July 31, 2017
 * @version August 3, 2018
 */
public interface AngularMomentumRate extends Quantity {

    /**
     * Holds the SI unit (Système International d'Unités) for this quantity.
     */
    @SuppressWarnings("unchecked")
    public final static Unit<AngularMomentumRate> UNIT 
       = (Unit<AngularMomentumRate>) SI.KILOGRAM.times(SI.METER.divide(SI.SECOND).pow(2));

}
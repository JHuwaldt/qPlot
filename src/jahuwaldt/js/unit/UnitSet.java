/**
 * UnitSet -- A container for self-consistent and often coherent unit sets.
 *
 * Copyright (C) 2008-2025, by Joseph A. Huwaldt. All rights reserved.
 *
 * This library is free software; you can redistribute it and/or modify it under the terms
 * of the GNU Lesser General Public License as published by the Free Software Foundation;
 * either version 3 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along with
 * this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package jahuwaldt.js.unit;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.Objects;
import javax.measure.converter.ConversionException;
import javax.measure.converter.UnitConverter;
import javax.measure.quantity.*;
import javax.measure.unit.NonSI;
import static javax.measure.unit.NonSI.*;
import static javax.measure.unit.SI.*;
import javax.measure.unit.Unit;
import javolution.xml.XMLFormat;
import javolution.xml.stream.XMLStreamException;

/**
 * A class that contains a set of units (generally made self-consistent if not coherent)
 * and also provides lists (sets) of related units.
 *
 * <p> Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt, Date: July 12, 2008
 * @version May 14, 2025
 */
public final class UnitSet implements Cloneable {

    /**
     * The type of unit system being used.
     */
    public enum UnitSystem {

        /**
         * Constant used to indicate that the coherent SI units should be used.
         */
        SI_MKS,
        /**
         * Constant used to indicate that the coherent metric (cm-gram-sec) units should be used.
         */
        CGS,
        /**
         * Constant used to indicate that coherent US Customary units (ft-slug-sec) should be
         * used.
         */
        US_FSS,
        /**
         * Constant used to indicate that coherent US Customary units (inch-slinch-sec) should be
         * used.
         */
        US_ISS,
        /**
         * Constant used to indicate that coherent US Customary units (ft-lbm-sec) should be
         * used.
         */
        US_FPS,
        /**
         * Constant used to indicate that a custom set of units is being used which
         * may or may <em>not</em> be coherent.
         */
        CUSTOM
    }

    /**
     * The different unit set types in this collection.
     */
    public enum SetType {
        DIMENSIONLESS, TIME, LENGTH, MASS, ANGLE, AREA, VOLUME, VELOCITY, ACCELERATION,
        FORCE, INERTIA, MASS_DENSITY, ANGULAR_VELOCITY, ANGULAR_ACCELERATION, TORQUE,
        PRESSURE, ANGULAR_MOMENTUM, ANGULAR_MOMENTUM_RATE, MAGNETIC_FLUX_DENSITY,
        INV_TIME, LINEAR_STIFFNESS, LINEAR_DAMPING, ROT_STIFFNESS, ROT_DAMPING;
        
        /**
         * Return the array of unit options for this unit set type.
         *
         * @return An array containing a set of specific units that apply to this type of
         *         unit.
         */
        public Unit[] getSet() {
            return UnitSet.getSet(this);
        }
    }

    /**
     * The angular unit "degree".
     */
    public static final Unit DEG = DEGREE_ANGLE;

    /**
     * The angular unit "radian".
     */
    public static final Unit RAD = Angle.UNIT;

    private static final Unit<Acceleration> FPS2 = FOOT.divide(SECOND.pow(2)).asType(Acceleration.class);
    private static final Unit<Acceleration> IPS2 = INCH.divide(SECOND.pow(2)).asType(Acceleration.class);
    
    //  A collection of unit sets (arrays of related and compatible units).
    private static final HashMap<SetType, Unit[]> SETS = new HashMap();

    static {
        Unit<Length> CM = CENTIMETER;
        Unit<Length> MM = MILLIMETER;
        Unit MM2 = MM.pow(2);
        Unit CM2 = CM.pow(2);
        Unit M2 = SQUARE_METRE;
        Unit IN2 = INCH.pow(2);
        Unit FT2 = FOOT.pow(2);
        Unit MM3 = MM2.times(MM);
        Unit CM3 = CM2.times(CM);
        Unit M3 = CUBIC_METRE;
        Unit IN3 = CUBIC_INCH;
        Unit FT3 = FT2.times(FOOT);

        {
            Unit[] unitArr = {Dimensionless.UNIT};
            SETS.put(SetType.DIMENSIONLESS, unitArr);
        }
        {
            Unit[] unitArr = {SECOND, MINUTE, HOUR, DAY};
            SETS.put(SetType.TIME, unitArr);
        }
        {
            Unit[] unitArr = {SECOND.inverse(), MINUTE.inverse(), HOUR.inverse(), DAY.inverse()};
            SETS.put(SetType.INV_TIME, unitArr);
        }
        {
            Unit[] unitArr = {MM, CM, METER, KILOMETER,
                    INCH, FOOT, NAUTICAL_MILE, MILE};
            SETS.put(SetType.LENGTH, unitArr);
        }
        {
            Unit[] unitArr = {GRAM, KILOGRAM, METRIC_TON, OUNCE, POUND, SLUG, SLINCH, TON_US};
            SETS.put(SetType.MASS, unitArr);
        }
        {
            Unit[] unitArr = {RADIAN, DEGREE_ANGLE, REVOLUTION, SECOND_ANGLE, MINUTE_ANGLE };
            SETS.put(SetType.ANGLE, unitArr);
        }
        
        {
            Unit[] unitArr = {MM2, CM2, M2, HECTARE, KILOMETER.pow(2),
                    IN2, FT2, MILE.pow(2)};
            SETS.put(SetType.AREA, unitArr);
        }
        {
            Unit[] unitArr = {MM3, CM3, LITER, M3, KILOMETER.pow(3),
                    IN3, FT3, MILE.pow(3)};
            SETS.put(SetType.VOLUME, unitArr);
        }
        
        {
            Unit[] unitArr = {MM.divide(SECOND), CM.divide(SECOND), METERS_PER_SECOND, KILOMETERS_PER_HOUR,
                INCH.divide(SECOND), FEET_PER_SECOND, KNOT, MILES_PER_HOUR};
            SETS.put(SetType.VELOCITY, unitArr);
        }
        {
            Unit[] unitArr = {MM.divide(SECOND.pow(2)), CM.divide(SECOND.pow(2)), METERS_PER_SQUARE_SECOND,
                INCH.divide(SECOND.pow(2)), FPS2, NonSI.G};
            SETS.put(SetType.ACCELERATION, unitArr);
        }
        
        {
            Unit[] unitArr = {DYNE, NEWTON, KILOGRAM_FORCE, POUND_FORCE, POUNDAL};
            SETS.put(SetType.FORCE, unitArr);
        }
       
        {
            Unit[] unitArr = {KILOGRAM.times(CM2), KILOGRAM.times(M2),
                    POUND.times(IN2), POUND.times(FT2), SLUG.times(FT2), SLINCH.times(IN2)};
            SETS.put(SetType.INERTIA, unitArr);
        }
        {
            Unit[] unitArr = {KILOGRAM.divide(CM3), KILOGRAM.divide(M3),
                    POUND.divide(IN3), POUND.divide(FT3), SLUG.divide(IN3), SLUG.divide(FT3), SLINCH.divide(IN3)};
            SETS.put(SetType.MASS_DENSITY, unitArr);
        }
        {
            Unit[] unitArr = {RADIAN.divide(SECOND), DEGREE_ANGLE.divide(SECOND), REVOLUTION.divide(SECOND)};
            SETS.put(SetType.ANGULAR_VELOCITY, unitArr);
        }
        {
            Unit[] unitArr = {AngularAcceleration.UNIT, DEGREE_ANGLE.divide(SECOND.pow(2)), REVOLUTION.divide(SECOND.pow(2))};
            SETS.put(SetType.ANGULAR_ACCELERATION, unitArr);
        }
        {
            Unit[] unitArr = {PASCAL, BAR, POUNDS_PER_SQUARE_INCH, POUNDS_PER_SQUARE_FOOT, 
                ATMOSPHERE, MILLIMETER_OF_MERCURY};
            SETS.put(SetType.PRESSURE, unitArr);
        }
        {
            Unit[] unitArr = {NEWTON.times(CM), Torque.UNIT, POUND_FORCE.times(INCH), POUND_FORCE.times(FOOT)};
            SETS.put(SetType.TORQUE, unitArr);
        }
        {
            Unit[] unitArr = {KILOGRAM.times(CM.pow(2).divide(SECOND)), KILOGRAM.times(METER.pow(2).divide(SECOND)),
                    POUND.times(FOOT.pow(2).divide(SECOND)), SLUG.times(FOOT.pow(2).divide(SECOND)) };
            SETS.put(SetType.ANGULAR_MOMENTUM, unitArr);
        }
        {
            Unit[] unitArr = {KILOGRAM.times(CM.divide(SECOND).pow(2)), KILOGRAM.times(METER.divide(SECOND).pow(2)),
                    POUND.times(FOOT.divide(SECOND).pow(2)), SLUG.times(FOOT.divide(SECOND).pow(2)) };
            SETS.put(SetType.ANGULAR_MOMENTUM_RATE, unitArr);
        }
        {
            Unit[] unitArr = {TESLA, GAUSS, NEWTON.divide(AMPERE.times(METER)),POUND_FORCE.divide(AMPERE.times(FOOT))};
            SETS.put(SetType.MAGNETIC_FLUX_DENSITY, unitArr);
        }
        {
            Unit[] unitArr = {NEWTON.divide(CENTIMETER),LinearStiffness.UNIT,POUND_FORCE.divide(INCH),POUND_FORCE.divide(FOOT)};
            SETS.put(SetType.LINEAR_STIFFNESS, unitArr);
        }
        {
            Unit[] unitArr = {LinearDamping.UNIT,KILOGRAM.divide(SECOND),POUND_FORCE.divide(FEET_PER_SECOND)};
            SETS.put(SetType.LINEAR_DAMPING, unitArr);
        }
        {
            Unit[] unitArr = {JOULE.divide(RADIAN),RotationalStiffness.UNIT,NEWTON.times(METER).divide(DEG),
                POUND_FORCE.times(FOOT).divide(RADIAN),POUND_FORCE.times(FOOT).divide(DEG)};
            SETS.put(SetType.ROT_STIFFNESS, unitArr);
        }
        {
            Unit[] unitArr = {NEWTON.times(CENTIMETER).times(SECOND).divide(RADIAN),JOULE.times(SECOND).divide(RADIAN),RotationalDamping.UNIT,
                POUND_FORCE.times(INCH).times(SECOND).divide(RADIAN),POUND_FORCE.times(FOOT).times(SECOND).divide(RADIAN)};
            SETS.put(SetType.ROT_DAMPING, unitArr);
        }
    }

    //  The type code for this unit set.
    private UnitSystem type = UnitSystem.SI_MKS;
    
    //  Flag indicating if the unit set is coherent or not.
    private boolean isCoherent = false;
    
    //  Flag indicating if the unit set is consistent or not.
    private boolean isConsistent = false;

    //  The various units in this unit set.
    private Unit<Duration> time;
    private Unit<Length> length;
    private Unit<Mass> mass;
    private Unit<Angle> angle;
    
    //  Derived units.
    private Unit<Area> area;
    private Unit<Volume> volume;
    private Unit<Velocity> velocity;
    private Unit<Acceleration> accel;
    private Unit<Force> force;
    private Unit<VolumetricDensity> massDensity;
    private Unit<Inertia> inertia;
    private Unit<AngularVelocity> angularVelocity;
    private Unit<AngularAcceleration> angularAcceleration;
    private Unit<Pressure> pressure;
    private Unit<Torque> torque;
    private Unit<AngularMomentum> angMomentum;
    private Unit<AngularMomentumRate> angMomentumRate;
    private Unit<MagneticFluxDensity> magFluxDensity;
    private Unit<InverseTime> invTime;
    private Unit<LinearStiffness> linStiffness;
    private Unit<LinearDamping> linDamping;
    private Unit<RotationalStiffness> rotStiffness;
    private Unit<RotationalDamping> rotDamping;
    

    /**
     * Construct a coherent set of units based on the system identification provided.
     *
     * @param system The Unit System type.
     */
    public UnitSet(UnitSystem system) {
        Objects.requireNonNull(system, "system == null");
        //  Define the fundamental units.
        time = SECOND;
        angle = DEG;

        switch (system) {
            case US_FSS:
                length = FOOT;
                mass = SLUG;
                break;
            
            case US_ISS:
                length = INCH;
                mass = SLINCH;
                break;
                
            case US_FPS:
                length = FOOT;
                mass = POUND;
                break;

            case CGS:
                length = CENTIMETER;
                mass = GRAM;
                break;
                
            case SI_MKS:
            case CUSTOM:
                length = METER;
                mass = KILOGRAM;
                break;
        }
        this.type = system;
        this.isCoherent = true;

        //  Create a consistent derived unit set.
        makeConsistent();

    }

    /**
     * Method that returns the Unit System for this unit set.
     * 
     * @return The UnitSystem for this unit set.
     */
    public UnitSystem getSystem() {
        return type;
    }

    /**
     * Returns an array of units of the specified type (array of related units).
     *
     * @param type The unit type to return an array of units for.
     * @return A copy of the unit set array requested (changing it does not change the set).
     */
    public static Unit[] getSet(SetType type) {
        synchronized (SETS) {
            Unit[] set = SETS.get(type);
            return (set != null ? set.clone() : null);      //  Return a copy so that the master list can't be changed.
        }
    }

    /**
     * Return <code>true</code> if this unit set is coherent. Coherent means that the
     * derived units in this set are a product of powers of base units with no other
     * proportionality factor than one.
     *
     * @return true if this unit set is coherent.
     * @see #isConsistent() 
     */
    public boolean isCoherent() {
        return isCoherent;
    }

    /**
     * Return <code>true</code> if this unit set is consistent. Consistent means that the
     * derived units are made up of powers of the base units though there may be
     * conversion factors involved.
     *
     * @return true if this unit set is consistent.
     * @see #makeConsistent()
     * @see #isCoherent()
     */
    public boolean isConsistent() {
        return isConsistent;
    }

    /**
     * Makes this unit set consistent by deriving a complete set of units for this
     * application based on the fundamental or base units of time, length, mass and angle.
     * Consistent means that the derived units in this set are all derived from the base
     * units.
     *
     * @see #isConsistent()
     * @see #isCoherent()
     */
    public void makeConsistent() {

        area = length.pow(2).asType(Area.class);
        volume = length.pow(3).asType(Volume.class);
        velocity = length.divide(time).asType(Velocity.class);
        accel = length.divide(time.pow(2)).asType(Acceleration.class);
        
        if (equivUnit(mass, KILOGRAM) && equivUnit(accel, METERS_PER_SQUARE_SECOND))
            force = NEWTON;
        else if (equivUnit(mass, KILOGRAM) && equivUnit(accel, G))
            force = KILOGRAM_FORCE;
        else if (equivUnit(mass, GRAM) && equivUnit(accel, CENTIMETER.divide(SECOND.pow(2))))
            force = DYNE;
        else if (equivUnit(mass, SLUG) && equivUnit(accel, FPS2))
            force = POUND_FORCE;
        else if (equivUnit(mass, SLINCH) && equivUnit(accel, IPS2))
            force = POUND_FORCE;
        else if (equivUnit(mass, POUND) && equivUnit(accel, FPS2))
            force = POUNDAL;
        else if (equivUnit(mass, POUND) && equivUnit(accel, G))
            force = POUND_FORCE;
        else
            force = mass.times(accel).asType(Force.class);
        
        massDensity = mass.divide(volume).asType(VolumetricDensity.class);
        inertia = mass.times(area).asType(Inertia.class);
        
        angularVelocity = angle.divide(time).asType(AngularVelocity.class);
        angularAcceleration = angle.divide(time.pow(2)).asType(AngularAcceleration.class);
        
        pressure = force.divide(length.times(length)).asType(Pressure.class);
        
        torque = force.times(length).asType(Torque.class);
        
        angMomentum = mass.times(length.pow(2).divide(time)).asType(AngularMomentum.class);
        angMomentumRate = mass.times(length.divide(time).pow(2)).asType(AngularMomentumRate.class);

        magFluxDensity = force.divide(AMPERE.times(length)).asType(MagneticFluxDensity.class);
        
        invTime = time.inverse().asType(InverseTime.class);
        
        linStiffness = force.divide(length).asType(LinearStiffness.class);
        linDamping = force.divide(velocity).asType(LinearDamping.class);
        rotStiffness = force.times(length).divide(angle).asType(RotationalStiffness.class);
        rotDamping = force.times(length).divide(angularVelocity).asType(RotationalDamping.class);
        
        //  The derived units are now consistent with the fundamental units.
        isConsistent = true;

        //  Make sure the newly derived units are in the unit sets.
        addUnitsToSets();

        //  Does this represent one of the standard coherent unit systems?
        if (time.equals(SECOND)) {
            if (length.equals(METER) && mass.equals(KILOGRAM)) {
                type = UnitSystem.SI_MKS;
                isCoherent = true;
            } else if (length.equals(CENTIMETER) && mass.equals(GRAM)) {
                type = UnitSystem.CGS;
                isCoherent = true;
            } else if (length.equals(FOOT)) {
                if (mass.equals(SLUG)) {
                    type = UnitSystem.US_FSS;
                    isCoherent = true;
                } else if (mass.equals(POUND)) {
                    type = UnitSystem.US_FPS;
                    isCoherent = true;
                }
            } else if (length.equals(INCH) && mass.equals(SLINCH)) {
                type = UnitSystem.US_ISS;
                isCoherent = true;
            }
        }
        
    }
    
    /**
     * Return true if two units are equivalent to one another.  Equivalent means that
     * the conversion from unit1 to unit 2 is an identity (1.0).
     * 
     * @param unit1 The 1st unit to compare.
     * @param unit2 The 2nd unit to compare.
     * @return true if no conversion is required between unit1 and unit2.
     */
    private boolean equivUnit(Unit unit1, Unit unit2) {
        try {
            UnitConverter cvt = unit1.getConverterTo(unit2);
            return cvt.equals(UnitConverter.IDENTITY);
            
        } catch (ConversionException ignore) {
            return false;
        }
    }

    /**
     * Method that ensures that all the current units are in the unit sets.
     */
    private void addUnitsToSets() {
        //  Time
        Unit[] set = getSet(SetType.TIME);
        if (!unitInSet(set, time))
            addUnitToSet(SetType.TIME, time);

        //  Mass
        set = getSet(SetType.MASS);
        if (!unitInSet(set, mass))
            addUnitToSet(SetType.MASS, mass);

        //  Length
        set = getSet(SetType.LENGTH);
        if (!unitInSet(set, length))
            addUnitToSet(SetType.LENGTH, length);

        //  Angle
        set = getSet(SetType.ANGLE);
        if (!unitInSet(set, angle))
            addUnitToSet(SetType.ANGLE, angle);

        
        //  Area
        set = getSet(SetType.AREA);
        if (!unitInSet(set, area))
            addUnitToSet(SetType.AREA, area);
        
        //  Volume
        set = getSet(SetType.VOLUME);
        if (!unitInSet(set, volume))
            addUnitToSet(SetType.VOLUME, volume);
        
        //  Velocity
        set = getSet(SetType.VELOCITY);
        if (!unitInSet(set, velocity))
            addUnitToSet(SetType.VELOCITY, velocity);
        
        //  Acceleration
        set = getSet(SetType.ACCELERATION);
        if (!unitInSet(set, accel))
            addUnitToSet(SetType.ACCELERATION, accel);
        
        //  Force
        set = getSet(SetType.FORCE);
        if (!unitInSet(set, force))
            addUnitToSet(SetType.FORCE, force);
        
        //  Mass density
        set = getSet(SetType.MASS_DENSITY);
        if (!unitInSet(set, massDensity))
            addUnitToSet(SetType.MASS_DENSITY, massDensity);

        //  Inertia
        set = getSet(SetType.INERTIA);
        if (!unitInSet(set, inertia))
            addUnitToSet(SetType.INERTIA, inertia);

        //  Angular velocity
        set = getSet(SetType.ANGULAR_VELOCITY);
        if (!unitInSet(set, angularVelocity))
            addUnitToSet(SetType.ANGULAR_VELOCITY, angularVelocity);
        
        //  Angular acceleration
        set = getSet(SetType.ANGULAR_ACCELERATION);
        if (!unitInSet(set, angularAcceleration))
            addUnitToSet(SetType.ANGULAR_ACCELERATION, angularAcceleration);
        
        //  Pressure
        set = getSet(SetType.PRESSURE);
        if (!unitInSet(set, pressure))
            addUnitToSet(SetType.PRESSURE, pressure);
        
        //  Torque
        set = getSet(SetType.TORQUE);
        if (!unitInSet(set, torque))
            addUnitToSet(SetType.TORQUE, torque);
        
        //  Angular Momentum
        set = getSet(SetType.ANGULAR_MOMENTUM);
        if (!unitInSet(set, angMomentum))
            addUnitToSet(SetType.ANGULAR_MOMENTUM, angMomentum);
        
        //  Angular Momentum Rate
        set = getSet(SetType.ANGULAR_MOMENTUM_RATE);
        if (!unitInSet(set, angMomentumRate))
            addUnitToSet(SetType.ANGULAR_MOMENTUM_RATE, angMomentumRate);
        
        //  Magnetic Flux Density
        set = getSet(SetType.MAGNETIC_FLUX_DENSITY);
        if (!unitInSet(set, magFluxDensity))
            addUnitToSet(SetType.MAGNETIC_FLUX_DENSITY, magFluxDensity);
        
        //  Inverse Time
        set = getSet(SetType.INV_TIME);
        if (!unitInSet(set, invTime))
            addUnitToSet(SetType.INV_TIME, invTime);
        
        //  Linear Stiffness
        set = getSet(SetType.LINEAR_STIFFNESS);
        if (!unitInSet(set, linStiffness))
            addUnitToSet(SetType.LINEAR_STIFFNESS, linStiffness);
        
        //  Linear Damping
        set = getSet(SetType.LINEAR_DAMPING);
        if (!unitInSet(set, linDamping))
            addUnitToSet(SetType.LINEAR_DAMPING, linDamping);
        
        //  Rotational Stiffness
        set = getSet(SetType.ROT_STIFFNESS);
        if (!unitInSet(set, rotStiffness))
            addUnitToSet(SetType.ROT_STIFFNESS, rotStiffness);
        
        //  Rotational Damping
        set = getSet(SetType.ROT_DAMPING);
        if (!unitInSet(set, rotDamping))
            addUnitToSet(SetType.ROT_DAMPING, rotDamping);
                
    }

    /**
     * Returns true if the specified unit is in the given array of units.
     */
    private boolean unitInSet(Unit[] set, Unit unit) {
        int size = set.length;
        for (int i = 0; i < size; ++i)
            if (set[i].equals(unit))
                return true;
        return false;
    }

    /**
     * Method that adds the specified unit to the specified array of units by creating a
     * new array and adding the unit to the end of it.
     */
    private void addUnitToSet(SetType type, Unit unit) {
        synchronized (SETS) {
            Unit[] set = SETS.get(type);
            if (unitInSet(set, unit))
                return;
            int size = set.length;
            Unit[] newArray = new Unit[size + 1];
            System.arraycopy(set, 0, newArray, 0, size);
            newArray[size] = unit;
            SETS.put(type, newArray);
        }
    }

    /**
     * Return the unit that represents a dimensionless quantity or no dimension.
     * 
     * @return The dimensionless unit.
     */
    public Unit<Dimensionless> dimensionless() {
        return Dimensionless.UNIT;
    }
    
    /**
     * Return the duration of time units for this unit set.
     * 
     * @return The units of durations of time.
     */
    public Unit<Duration> time() {
        return time;
    }

    /**
     * Method used to set the time units in this unit set. All units that have a
     * time/duration component will be changed to use this time value after a call to
     * "makeCoherent()".
     *
     * @param unit the time unit to set this unit set to.
     * @throws ConversionException if the provided unit is not compatible with time
     * (seconds).
     * @see #makeConsistent()
     */
    public void setTime(Unit<Duration> unit) throws ConversionException {
        if (!unit.isCompatible(time))
            throw new ConversionException("Time units must be compatible with seconds. Input unit = " + unit);
        if (!unit.equals(time)) {
            Unit old = time;
            time = unit;
            isConsistent = false;
            if (!time.equals(SECOND)) {
                isCoherent = false;
                type = UnitSystem.CUSTOM;
            }
            propertyChange.firePropertyChange("Time", old, unit);
        }
    }

    /**
     * Return the length units for this unit set.
     * 
     * @return The length units.
     */
    public Unit<Length> length() {
        return length;
    }

    /**
     * Method used to set the length units in this unit set. All units that have a length
     * component will be changed to use this length value after a call to "makeCoherent()".
     *
     * @param unit the length unit to set this unit set to.
     * @throws ConversionException if the provided unit is not compatible with length
     * (meters).
     * @see #makeConsistent()
     */
    public void setLength(Unit<Length> unit) throws ConversionException {
        if (!unit.isCompatible(length))
            throw new ConversionException("Length units must be compatible with meters. Input unit = " + unit);
        if (!unit.equals(length)) {
            Unit old = length;
            type = UnitSystem.CUSTOM;
            isConsistent = false;
            isCoherent = false;
            length = unit;
            propertyChange.firePropertyChange("Length", old, unit);
        }
    }

    /**
     * Return the mass units for this unit set.
     * 
     * @return The mass units.
     */
    public Unit<Mass> mass() {
        return mass;
    }

    /**
     * Method used to set the mass units in this unit set. All units that have a mass
     * component will be changed to use this mass value after a call to "makeCoherent()".
     *
     * @param unit the mass unit to set this unit set to.
     * @throws ConversionException if the provided unit is not compatible with mass (kg).
     * @see #makeConsistent()
     */
    public void setMass(Unit<Mass> unit) throws ConversionException {
        if (!unit.isCompatible(mass))
            throw new ConversionException("Mass units must be compatible with kilograms. Input unit = " + unit);
        if (!unit.equals(mass)) {
            Unit old = mass;
            type = UnitSystem.CUSTOM;
            isConsistent = false;
            isCoherent = false;
            mass = unit;
            propertyChange.firePropertyChange("Mass", old, unit);
        }
    }

    /**
     * Return the angular measure units for this unit set.
     * 
     * @return The angular measure units.
     */
    public Unit<Angle> angle() {
        return angle;
    }

    /**
     * Method used to set the angular measure units in this unit set. All units that have an angular measure
     * component will be changed to use this value after a call to "makeCoherent()".
     *
     * @param unit the angle unit to set this unit set to.
     * @throws ConversionException if the provided unit is not compatible with angles (radian).
     * @see #makeConsistent()
     */
    public void setAngle(Unit<Angle> unit) throws ConversionException {
        if (!unit.isCompatible(angle))
            throw new ConversionException("Angle units must be compatible with radians. Input unit = " + unit);
        if (!unit.equals(angle)) {
            Unit old = angle;
            angle = unit;
            isConsistent = false;
            propertyChange.firePropertyChange("Angle", old, unit);
        }
    }

    /**
     * Return the area units.
     * 
     * @return Area units
     */
    public Unit<Area> area() {
        return area;
    }

    /**
     * Return the volume units.
     * 
     * @return Volume units
     */
    public Unit<Volume> volume() {
        return volume;
    }

    /**
     * Return the velocity units.
     * 
     * @return Velocity units
     */
    public Unit<Velocity> velocity() {
        return velocity;
    }
    
    /**
     * Return the acceleration units.
     * 
     * @return Acceleration units
     */
    public Unit<Acceleration> acceleration() {
        return accel;
    }
    
    /**
     * Return the force units.
     * 
     * @return Force units
     */
    public Unit<Force> force() {
        return force;
    }
    
    /**
     * Return the inertia units.
     * 
     * @return Inertia units
     */
    public Unit<Inertia> inertia() {
        return inertia;
    }

    /**
     * Return the mass density units.
     * 
     * @return Mass density units.
     */
    public Unit<VolumetricDensity> massDensity() {
        return massDensity;
    }

    /**
     * Return the angular velocity units.
     * 
     * @return Angular velocity units.
     */
    public Unit<AngularVelocity> angularVelocity() {
        return angularVelocity;
    }
    
    /**
     * Return the angular acceleration units.
     * 
     * @return Angular acceleration units.
     */
    public Unit<AngularAcceleration> angularAcceleration() {
        return angularAcceleration;
    }
    
    /**
     * Return the pressure units.
     * 
     * @return The pressure units.
     */
    public Unit<Pressure> pressure() {
        return pressure;
    }
        
    /**
     * Return the torque units.
     * 
     * @return The torque units.
     */
    public Unit<Torque> torque() {
        return torque;
    }
    
    /**
     * Return the angular momentum units.
     * 
     * @return The angular momentum units.
     */
    public Unit<AngularMomentum> angularMomentum() {
        return angMomentum;
    }
    
    /**
     * Return the angular momentum rate units.
     * 
     * @return The rate of change of angular momentum units.
     */
    public Unit<AngularMomentumRate> angularMomentumRate() {
        return angMomentumRate;
    }
    
    /**
     * Return the magnetic flux density units.
     * 
     * @return The rate of change of angular momentum units.
     */
    public Unit<MagneticFluxDensity> magneticFluxDensity() {
        return magFluxDensity;
    }
    
    /**
     * Return the inverse time units.
     * 
     * @return The inverse time duration units.
     */
    public Unit<InverseTime> inverseTime() {
        return invTime;
    }
    
    /**
     * Return the linear stiffness (force/distance) units.
     * 
     * @return The linear stiffness units.
     */
    public Unit<LinearStiffness> linearStiffness() {
        return linStiffness;
    }
    
    /**
     * Return the linear damping (force/velocity) units.
     * 
     * @return The linear damping units.
     */
    public Unit<LinearDamping> linearDamping() {
        return linDamping;
    }
    
    /**
     * Return the rotational stiffness (energy/angle) units.
     * 
     * @return The rotational stiffness units.
     */
    public Unit<RotationalStiffness> rotationalStiffness() {
        return rotStiffness;
    }
    
    /**
     * Return the rotational damping (energy/angular velocity) units.
     * 
     * @return The rotational damping units.
     */
    public Unit<RotationalDamping> rotationalDamping() {
        return rotDamping;
    }
        
    /**
     * Creates and returns a copy of this object.
     * 
     * @return A clone of this UnitSet.
     */
    @Override
    public Object clone() {
        Object result = null;

        try {
            // Make a shallow copy.
            result = super.clone();

            //  The clone must not share the original's listeners.
            ((UnitSet)result).propertyChange = new PropertyChangeSupport(result);

        } catch (Exception e) {
            // Can't happen if this object implements Cloneable.
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Compares this UnitSet against the specified object for strict equality.
     *
     * @param obj the object to compare with.
     * @return <code>true</code> if this UnitSet is identical to that object;
     *         <code>false</code> otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if ((obj == null) || (obj.getClass() != this.getClass()))
            return false;

        UnitSet that = (UnitSet)obj;
        if (type != that.type)
            return false;
        if (!time.equals(that.time))
            return false;
        if (!angle.equals(that.angle))
            return false;
        if (!length.equals(that.length))
            return false;
        if (!mass.equals(that.mass))
            return false;
        if (!area.equals(that.area))
            return false;
        if (!volume.equals(that.volume))
            return false;
        if (!velocity.equals(that.velocity))
            return false;
        if (!accel.equals(that.accel))
            return false;
        if (!massDensity.equals(that.massDensity))
            return false;
        if (!inertia.equals(that.inertia))
            return false;
        if (!angularVelocity.equals(that.angularVelocity))
            return false;
        if (!angularAcceleration.equals(that.angularAcceleration))
            return false;
        if (!pressure.equals(that.pressure))
            return false;
        if (!angMomentum.equals(that.angMomentum))
            return false;
        if (!angMomentumRate.equals(that.angMomentumRate))
            return false;
        if (!magFluxDensity.equals(that.magFluxDensity))
            return false;
        if (!invTime.equals(that.invTime))
            return false;
        if (!linStiffness.equals(that.linStiffness))
            return false;
        if (!linDamping.equals(that.linDamping))
            return false;
        if (!rotStiffness.equals(that.rotStiffness))
            return false;
        if (!rotDamping.equals(that.rotDamping))
            return false;
        
        return torque.equals(that.torque);
    }

    /**
     * Returns the hash code for this UnitSet.
     *
     * @return the hash code value.
     */
    @Override
    public int hashCode() {
        return Objects.hash(type, time, length, mass, angle,
                area, volume, velocity, accel, massDensity, inertia, angularVelocity, angularAcceleration,
                pressure, torque, angMomentum, angMomentumRate, magFluxDensity, invTime, 
                linStiffness, linDamping, rotStiffness, rotDamping);
    }
    
    /**
     * Use this object to notify uses of changes in the inputs to a body part.
     */
    private transient PropertyChangeSupport propertyChange = new PropertyChangeSupport(this);
    
    public synchronized void addPropertyChangeListener(PropertyChangeListener l) {
        propertyChange.addPropertyChangeListener(l);
    }

    public synchronized void addPropertyChangeListener(String propertyName, PropertyChangeListener l) {
        propertyChange.addPropertyChangeListener(propertyName, l);
    }

    public synchronized void removePropertyChangeListener(PropertyChangeListener l) {
        propertyChange.removePropertyChangeListener(l);
    }

    public synchronized void removePropertyChangeListener(String propertyName, PropertyChangeListener l) {
        propertyChange.removePropertyChangeListener(propertyName, l);
    }

    public synchronized void clearPropertyChangeListeners() {
        PropertyChangeListener[] listeners = propertyChange.getPropertyChangeListeners();
        for (PropertyChangeListener l : listeners) {
            this.removePropertyChangeListener(l);
        }
    }
    
    /**
    * Holds the default XML representation for this class.
    */
    protected static final XMLFormat<UnitSet> XML = new XMLFormat<UnitSet>(UnitSet.class) {

        @Override
        public UnitSet newInstance(Class<UnitSet> cls, XMLFormat.InputElement xml) throws XMLStreamException {
            
            //  Parse out the unit system type.
            UnitSystem[] systems = UnitSystem.values();
            int typeIdx = xml.getAttribute("type", 0);
            UnitSystem type = systems[typeIdx];
            
            //  Create the new unit set.
            UnitSet db = new UnitSet(type);
            
            //  Parse out the units.
            boolean isConsistent = xml.getAttribute("isConsistent", true);
            Unit time = Unit.valueOf(xml.getAttribute("time", db.time.toString()));
            Unit length = Unit.valueOf(xml.getAttribute("length", db.length.toString()));
            Unit mass = Unit.valueOf(xml.getAttribute("mass", db.mass.toString()));
            Unit angle = Unit.valueOf(xml.getAttribute("angle", db.angle.toString()));
            db.setTime(time);
            db.setLength(length);
            db.setMass(mass);
            db.setAngle(angle);
            
            if (isConsistent)
                db.makeConsistent();
            
            return db;
        }
        
        @Override
        public void read(XMLFormat.InputElement xml, UnitSet db) throws XMLStreamException {
            //  Nothing to do.  Already read everything in in "newInstance".
        }

        @Override
        public void write(UnitSet db, XMLFormat.OutputElement xml) throws XMLStreamException {
            xml.setAttribute("type", db.type.ordinal());
            xml.setAttribute("isConsistent", db.isConsistent);
            xml.setAttribute("time", db.time.toString());
            xml.setAttribute("length", db.length.toString());
            xml.setAttribute("mass", db.mass.toString());
            xml.setAttribute("angle", db.angle.toString());
        }
    };
    
}

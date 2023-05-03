
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        21.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

final public class Units {
    private Units(){}
    public static final double CENTI = 1e-2;        //centimeter constant
    public static final double KILO = 1e3;          //kilometer constant

    /**
     * class used to represent angle constants
     */
    public static class Angle{
        private Angle(){}
        public static final double RADIAN = 1;                          //radian constant
        public static final double TURN = 2 * Math.PI * RADIAN;         //turn constant
        public static final double DEGREE = TURN / 360;                 //degree constant
        public static final double T32 = TURN / Math.scalb(1, 32);      //T32 constant
    }

    /**
     * class used to represent length constants
     */
    public static class Length{
        private Length(){}
        public static final double METER = 1;                           //meter constant
        public static final double CENTIMETER = CENTI * METER;          //centimeter constant
        public static final double KILOMETER = KILO * METER;            //kilometer constant
        public static final double INCH = 2.54 * CENTIMETER;            //inch constant
        public static final double FOOT = 12 * INCH;                    //foot constant
        public static final double NAUTICAL_MILE = 1852 * METER;        //mile constant
    }

    /**
     * class used to represent time constants
     */
    public static class Time{
        private Time(){}
        public static final double SECOND = 1;              //second constant
        public static final double MINUTE = 60 * SECOND;    //minute constant
        public static final double HOUR = 60 * MINUTE;      //hour constant
    }

    /**
     * class used to represent speed constants
     */
    public static class Speed{
        private Speed(){}
        public static final double METER_PER_SECOND = Length.METER / Time.SECOND;           //m/s constant
        public static final double KNOT = Length.NAUTICAL_MILE / Time.HOUR;                 //knot constant
        public static final double KILOMETER_PER_HOUR = Length.KILOMETER / Time.HOUR;       //km/h constant
    }

    /**
     *
     * @param value : value to convert
     * @param fromUnit : unit from where we convert
     * @param toUnit : unit that we want to have
     * @return the value converted from the "fromUnit" to "toUnit"
     */
    public static double convert(double value, double fromUnit, double toUnit){
        return value * (fromUnit / toUnit);
    }

    /**
     *
     * @param value : value to convert
     * @param fromUnit : unit from where we convert
     * @return convert the value to the base unit
     */
    public static double convertFrom(double value, double fromUnit){
        return convert(value, fromUnit, 1);
    }

    /**
     *
     * @param value : value to convert
     * @param toUnit : unit that we want to have
     * @return convert from the base unit to the unit we want
     */
    public static double convertTo(double value, double toUnit){
        return convert(value, 1, toUnit);
    }
}
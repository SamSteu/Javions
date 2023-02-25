/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */

public record GeoPos(int longitudeT32, int latitudeT32){
    /**
     * throw an IllegalArgumentException if the latitude is not between -2 * 10^30 and 2 * 10^30
     */
    public GeoPos{
        if (!isValidLatitudeT32(latitudeT32)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }

    /**
     *
     * @param latT32 : latitude expressed in T32
     * @return true if the latitude is betwween -2 * 10^30 and 2 * 10^30
     */
    public static boolean isValidLatitudeT32(int latT32){
        /*
        if (-Math.scalb(1, 30) > latT32){
            return false;
        }
        if (latT32 > Math.scalb(1, 30)){
            return false;
        }
        return true;*/
        // why Math.scalb(1, 30) is too big?
        return (-(1 << 30) <= latT32) && (latT32 <= (1 << 30));
    }

    /**
     * @return the longitude in radians
     */
    public double longitude(){
        return Units.convertFrom(longitudeT32, Units.Angle.T32);
    }

    /**
     * @return the latitude in radians
     */
    public double latitude(){
        return Units.convertFrom(latitudeT32, Units.Angle.T32);
    }
    public String toString(){
        return "(" + Units.convert(longitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°, " +
                Units.convert(latitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°)";
    }
}

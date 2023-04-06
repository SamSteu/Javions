/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        24.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

public record GeoPos(int longitudeT32, int latitudeT32){
    /**
     * @throws IllegalArgumentException if the latitude is not between -2 * 10^30 and 2 * 10^30
     */
    public GeoPos{
        Preconditions.checkArgument(isValidLatitudeT32(latitudeT32));
    }

    /**
     *
     * @param latT32 : latitude expressed in T32
     * @return true if the latitude is betwween -2 * 10^30 and 2 * 10^30
     */
    public static boolean isValidLatitudeT32(int latT32){
        return (-(1 << 30) <= latT32) && (latT32 <= (1 << 30));
    }

    /**
     * @return the longitude in radians
     */
    public double longitude(){
        return Units.convert(longitudeT32, Units.Angle.T32, Units.Angle.RADIAN);
    }

    /**
     * @return the latitude in radians
     */
    public double latitude(){
        return Units.convert(latitudeT32, Units.Angle.T32, Units.Angle.RADIAN);
    };
    @Override

    public String toString(){
        return "(" + Units.convert(longitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°, " +
                Units.convert(latitudeT32, Units.Angle.T32, Units.Angle.DEGREE) + "°)";
    }
}

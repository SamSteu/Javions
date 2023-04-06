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
public class WebMercator {
    private WebMercator(){}
    /**
     *
     * @param zoomLevel
     * @param longitude in radian
     * @return the x coordinate corresponding to the longitude and the zoom level
     */
    public static double x(int zoomLevel, double longitude){
        return Math.scalb(1, 8 + zoomLevel) * ((Units.convertTo(longitude, Units.Angle.TURN)) + 0.5);
    }

    /**
     * @param zoomLevel
     * @param latitude in radian
     * @return the y coordinate corresponding to the latitude and the zoom level
     */
    public static double y(int zoomLevel, double latitude){
        return Math.scalb(1, 8 + zoomLevel) * (Units.convertTo(-Math2.asinh(Math.tan(latitude)), Units.Angle.TURN) + 0.5);
    }
}

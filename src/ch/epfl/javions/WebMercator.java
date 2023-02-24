/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
// class non instanciable?-----------------
public static class WebMercator {
    /**
     *
     * @param zoomLevel
     * @param longitude in radian
     * @return the x coordinate corresponding to the longitude and the zoom level
     */
    public static double x(int zoomLevel, double longitude){
        return Math.scalb(1, 8 + zoomLevel) * ((longitude / (2 * Math.PI)) + 0.5);
    }

    /**
     * @param zoomLevel
     * @param latitude in radian
     * @return the y coordinate corresponding to the latitude and the zoom level
     */
    public static double y(int zoomLevel, double latitude){
        return Math.scalb(1, 8 + zoomLevel) * (-((Math2.asinh(Math.tan(latitude)) / 2 * Math.PI) + 0.5));
    }
}

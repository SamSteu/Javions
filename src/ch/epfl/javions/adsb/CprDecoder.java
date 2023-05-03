/*
 *	Author:      Samuel Steullet
 *	Date:        16.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        16.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */


import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;

import java.nio.channels.IllegalChannelGroupException;

public class CprDecoder {
    private static final int NUMBER_LATITUDE_EVEN = 60;
    private static final int NUMBER_LATITUDE_ODD = 59;
    private static final double WIDTH_LATITUDE_EVEN = 1 / (double)NUMBER_LATITUDE_EVEN;
    private static final double WIDTH_LATITUDE_ODD = 1 / (double)NUMBER_LATITUDE_ODD;
    //Not instantiable :
    private CprDecoder(){}

    /**
     *
     * @param x0 : normalized longitude of even message
     * @param y0 : normalized latitude of even message
     * @param x1 . normalized longitude of odd message
     * @param y1 : normalized latitude of odd message
     * @param mostRecent : 0 or 1, the last message sent by plane
     * @return a GeoPos of the plane or null if the message is invalid
     * @throws IllegalArgumentException if most recent is not equal to 0 or 1
     */
    public static GeoPos decodePosition(double x0, double y0, double x1, double y1, int mostRecent) {
        Preconditions.checkArgument(!((mostRecent != 0) && (mostRecent != 1)));

        int zoneLatitude = (int) Math.rint(y0 * 59 - y1 * 60);
        int zoneLatitudePair = 0;
        int zoneLatitudeImpair = 0;
        double largeurZoneLatitudePair = 1 / 60.;
        double largeurZoneLatitudeImpair = 1 / 59.;
        //find the latitude area :
        if (zoneLatitude < 0) {
            zoneLatitudePair = zoneLatitude + 60;
            zoneLatitudeImpair = zoneLatitude + 59;
        } else {
            zoneLatitudePair = zoneLatitude;
            zoneLatitudeImpair = zoneLatitude;
        }
        //find the latitude :
        double latitudePair = largeurZoneLatitudePair * (zoneLatitudePair + y0);
        double latitudeImpair = largeurZoneLatitudeImpair * (zoneLatitudeImpair + y1);
        double longitudePair = 0;
        double longitudeImpair = 0;
        //find the number of longitude area :
        double APair = Math.acos(1 - ((1 - Math.cos(2 * Math.PI * largeurZoneLatitudePair)) / (Math.cos(Units.convert(latitudePair, Units.Angle.TURN, Units.Angle.RADIAN)) * Math.cos(Units.convert(latitudePair, Units.Angle.TURN, Units.Angle.RADIAN)))));
        double AImpair = Math.acos(1 - ((1 - Math.cos(2 * Math.PI * largeurZoneLatitudePair)) / (Math.cos(Units.convert(latitudeImpair, Units.Angle.TURN, Units.Angle.RADIAN)) * Math.cos(Units.convert(latitudeImpair, Units.Angle.TURN, Units.Angle.RADIAN)))));
        int numberZonesLongitudesPair = 0;
        int numberZonesLongitudesImpair = 0;
        //checks if we are in the pole :
        if (Double.isNaN(APair)) {
            numberZonesLongitudesPair = 1;
        } else {
            numberZonesLongitudesPair = (int) Math.floor((2 * Math.PI) / APair);
            numberZonesLongitudesImpair = (int) Math.floor((2 * Math.PI) / AImpair);
            if (numberZonesLongitudesImpair != numberZonesLongitudesPair){
                return null;
            }
        }
        numberZonesLongitudesImpair = numberZonesLongitudesPair - 1;
        //find the longitude zone :
        int zoneLongitude = (int) Math.rint(x0 * numberZonesLongitudesImpair - x1 * numberZonesLongitudesPair);
        double zoneLongitudePair = 0;
        double zoneLongitudeImpair = 0;
        if (zoneLongitude < 0) {
            zoneLongitudePair = zoneLongitude + numberZonesLongitudesPair;
            zoneLongitudeImpair = zoneLongitude + numberZonesLongitudesImpair;
        } else {
            zoneLongitudePair = zoneLongitude;
            zoneLongitudeImpair = zoneLongitudePair;
        }
        //find longitudes :
        if (numberZonesLongitudesPair == 1) {
            longitudePair = x0;
            longitudeImpair = x1;
        } else {
            longitudePair = (1 / (double) numberZonesLongitudesPair) * (zoneLongitudePair + x0);
            longitudeImpair = (1 / (double) numberZonesLongitudesImpair) * (zoneLongitudeImpair + x1);
        }
        //recenter the angles :
        if (longitudePair >= 0.5) {
            longitudePair -= 1;
        }
        if (longitudeImpair >= 0.5) {
            longitudeImpair -= 1;
        }
        if (latitudePair >= 0.5) {
            latitudePair -= 1;
        }
        if (latitudeImpair >= 0.5) {
            latitudeImpair -= 1;
        }
        longitudePair = Units.convert(longitudePair, Units.Angle.TURN, Units.Angle.DEGREE);
        longitudeImpair = Units.convert(longitudeImpair, Units.Angle.TURN, Units.Angle.DEGREE);
        latitudePair = Units.convert(latitudePair, Units.Angle.TURN, Units.Angle.DEGREE);
        latitudeImpair = Units.convert(latitudeImpair, Units.Angle.TURN, Units.Angle.DEGREE);

        switch (mostRecent) {
            //return the pair longitudes and latitudes if the mostRecent is pair (the angles are converted from degree to T32) :
            case 0:
                try {
                    new GeoPos((int) Units.convert(longitudePair, Units.Angle.DEGREE, Units.Angle.T32), (int) Units.convert(latitudePair, Units.Angle.DEGREE, Units.Angle.T32));
                    //if can't create a new GeoPos because the arguments are false :
                } catch (IllegalArgumentException e) {
                    return null;
                }
                return new GeoPos((int) Units.convert(longitudePair, Units.Angle.DEGREE, Units.Angle.T32), (int) Units.convert(latitudePair, Units.Angle.DEGREE, Units.Angle.T32));
            //return the odd longitudes and latitudes if the mostRecent is odd :
            case 1:
                try {
                    new GeoPos((int) Units.convert(longitudeImpair, Units.Angle.DEGREE, Units.Angle.T32), (int) Units.convert(latitudeImpair, Units.Angle.DEGREE, Units.Angle.T32));
                    //if can't create a new GeoPos because the arguments are false (the angles are converted from degree to T32) :
                } catch (IllegalArgumentException e) {
                    return null;
                }
                return new GeoPos((int) Units.convert(longitudeImpair, Units.Angle.DEGREE, Units.Angle.T32), (int) Units.convert(latitudeImpair, Units.Angle.DEGREE, Units.Angle.T32));

        }
        return null;
    }
}

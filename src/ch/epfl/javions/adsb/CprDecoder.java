/*
 *	Author:      Samuel Steullet
 *	Date:        16.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        16.03.2023
 */


import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;

import java.nio.channels.IllegalChannelGroupException;

public class CprDecoder {
    //Not instantiable :
    private CprDecoder(){}
    public static GeoPos decodePosition(double x0, double y0, double x1, double y1, int mostRecent){
        if ((mostRecent != 0) && (mostRecent != 1)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        int zoneLatitude = (int)Math.rint(y0 * 59 - y1 * 60);
        int zoneLatitudePair = 0;
        int zoneLatitudeImpair = 0;
        double largeurZoneLatitudePair = 1 / 60.;
        double largeurZoneLatitudeImpair = 1 / 59.;
        //find the latitude area :
        if (zoneLatitude < 0){
            zoneLatitudePair = zoneLatitude + 60;
            zoneLatitudeImpair = zoneLatitude + 59;
        }
        else{
            zoneLatitudePair = zoneLatitude;
            zoneLatitudeImpair = zoneLatitude;
        }
        //find the latitude :
        double latitudePair = Units.convert(largeurZoneLatitudePair * (zoneLatitudePair + y0), Units.Angle.TURN, Units.Angle.DEGREE);
        double latitudeImpair = Units.convert(largeurZoneLatitudeImpair * (zoneLatitudeImpair + y1), Units.Angle.TURN, Units.Angle.DEGREE);;
        //find the number of longitude area :
        double APair = Math.acos(1 - ((1 - Math.cos(2 * Math.PI * largeurZoneLatitudePair)) / (Math.cos(latitudePair) * Math.cos(latitudePair))));
        int numberZonesLongitudesPair = 0;
        int numberZonesLongitudesImpair = 0;
        //checks if we are in the pole :
        if (Double.isNaN(APair)){
            numberZonesLongitudesPair = 1;
        }
        else{
            numberZonesLongitudesPair = (int)Math.floor((2 * Math.PI) / APair);
        }
        numberZonesLongitudesImpair = numberZonesLongitudesPair - 1;
        //find the longitude zone :
        int zoneLongitude = (int)Math.rint(x0 * numberZonesLongitudesImpair - x1 * numberZonesLongitudesPair);
        double zoneLongitudePair = 0;
        double zoneLongitudeImpair = 0;
        if (zoneLongitude < 0){
            zoneLongitudePair = zoneLongitude + numberZonesLongitudesPair;
            zoneLongitudeImpair = zoneLongitude + numberZonesLongitudesImpair;
        }
        else{
            zoneLongitudePair = zoneLongitude;
            zoneLongitudeImpair = zoneLongitudePair;
        }
        //find longitudes :
        double longitudePair = Units.convert((1 / (double)numberZonesLongitudesPair) * (zoneLongitudePair + x0), Units.Angle.TURN, Units.Angle.DEGREE);
        double longitudeImpair = Units.convert((1 / (double)numberZonesLongitudesImpair) * (zoneLongitudeImpair + x1), Units.Angle.TURN, Units.Angle.DEGREE);
        switch (mostRecent){
            case 0 :
                return new GeoPos((int)Units.convert(longitudePair, Units.Angle.DEGREE, Units.Angle.T32), (int)Units.convert(latitudePair, Units.Angle.DEGREE, Units.Angle.T32));
            case 1 :
                return new GeoPos((int)Units.convert(longitudeImpair, Units.Angle.DEGREE, Units.Angle.T32), (int)Units.convert(latitudeImpair, Units.Angle.DEGREE, Units.Angle.T32));
        }
        return null;
    }
}

/*
 *	Author:      Samuel Steullet
 *	Date:        21.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        21.03.2023
 */

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CprDecoderTest {
    @Test
    void CprDecorderTestValue(){
        GeoPos pos1 = CprDecoder.decodePosition(Math.scalb(111600, -17), Math.scalb(94445, -17), Math.scalb(108865, -17), Math.scalb(77558, -17), 0);
        GeoPos pos2 = CprDecoder.decodePosition(0.62, 0.42, 0.6200000000000000001, 0.4200000000000000001, 0);
        GeoPos pos3 = CprDecoder.decodePosition(0.6865, 0.7253, 0.6695, 0.5963, 1);

        assertEquals(7.476062, Units.convert(pos1.longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 4);
        assertEquals(46.3233549, Units.convert(pos1.latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 4);

        assertEquals(-2.3186440486460924, Units.convert(pos2.longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);
        assertEquals(2.5199999939650297, Units.convert(pos2.latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);

        assertEquals(4.155517173931003, Units.convert(pos3.longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);
        assertEquals(46.35030507110059, Units.convert(pos3.latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);


        GeoPos gP1 = CprDecoder.decodePosition(0.3, 0.3, 0.3, 0.3, 1);
        GeoPos gP0 = CprDecoder.decodePosition(0.3, 0.3, 0.3, 0.3, 0);

        double lon0InDegrees = 1.8305084947496653;
        double lat0InDegrees = 1.7999999597668648;
        double lon1InDegrees = 1.862068958580494;
        double lat1InDegrees = 1.8305084947496653;
        assertEquals(lon1InDegrees, Units.convert(gP1.longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);
        assertEquals(lat1InDegrees, Units.convert(gP1.latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);
        assertEquals(lon0InDegrees, Units.convert(gP0.longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);
        assertEquals(lat0InDegrees, Units.convert(gP0.latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE), 1e-7);


        double lat0 = Math.scalb((double) 93000, -17);
        double lon0 = Math.scalb((double) 51372, -17);
        double lat1 = Math.scalb((double) 74158, -17);
        double lon1 = Math.scalb((double) 50194, -17);

        GeoPos gpt = CprDecoder.decodePosition(lon0, lat0, lon1, lat1, 0);
        //assertEquals(3.91937255859375, Units.convertTo(gpt.longitude(), Units.Angle.DEGREE));
        //assertEquals(52.25720214843750, Units.convertTo(gpt.latitude(), Units.Angle.DEGREE));

        GeoPos gP11 = CprDecoder.decodePosition(lat0, lon0, lon1, lat1, 0);
        GeoPos gP22 = CprDecoder.decodePosition(lon1, lat0, lon0, lat1, 0);
        //GeoPos gP33 = CprDecoder.decodePosition(lat1, lat0, lon1, lon0, 0);

        System.out.println(gpt);
        System.out.println(gP11);
        System.out.println(gP22);
        //System.out.println(gP33);
    }
}

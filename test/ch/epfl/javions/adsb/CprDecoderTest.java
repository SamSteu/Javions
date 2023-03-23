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
        System.out.println(CprDecoder.decodePosition(0.62, 0.42, 0.6200000000000000001, 0.4200000000000000001, 0));
        System.out.println(CprDecoder.decodePosition(0.6865, 0.7253, 0.6695, 0.5963, 1));
        assertEquals(7.476062, pos1.longitude(), 4);
        assertEquals(46.3233549, pos1.latitude(), 4);

        /*
        GeoPos pos2 = CprDecoder.decodePosition(Math.scalb(90019, -17), Math.scalb(95088, -17), Math.scalb(8329, -17), Math.scalb(85624, -17), 1);
        assertEquals(0.6867904663085938, pos2.longitude(), 4);
        assertEquals(0.7254638671875, pos2.latitude(), 4);*/
    }
}

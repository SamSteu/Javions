/*
 *	Author:      Samuel Steullet
 *	Date:        31.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        31.03.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Units;
import org.junit.experimental.theories.suppliers.TestedOn;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AirborneVelocityMessageTest {
    private double[] getTrackOrHeading(int[] resultante){
        double angleGround = 0;
        //the angle cannot be defined if the norm is zero, so return null :
        if ((resultante[0] == 0) && (resultante[1] == 0)){
            return null;
        }

        //checks the different cases of atan2 to have the angle clock-wise  from the north (the angle will be in radians)
        //if the y coordinates is smaller than 0, calculates the negative atan2 and add pi / 2 :
        if (resultante[1] < 0){
            angleGround = -Math.atan2(resultante[1], resultante[0]) + (Math.PI / 2.);
        }
        else{
            //if the y coordinates is positive and the x coordinates is also positive,
            //the angle is equal to pi / 2 - atan2 :
            if ((resultante[0] >= 0) && (resultante[1] >= 0)){
                angleGround = (Math.PI / 2.) - Math.atan2(resultante[1], resultante[0]);
            }
            //if the y coordinates is positive and the x coordinates is negative, the angle
            //will be (3 * pi) / 2 + pi - atan2 :
            else if ((resultante[0] < 0) && (resultante[1] >= 0)){
                angleGround = (3 * Math.PI) / 2. + (Math.PI - Math.atan2(resultante[1], resultante[0]));
            }
        }
        double[] returnList = {angleGround};
        return returnList;

    }
    @Test
    void AirborneVelocityMessageTestTrackOrHeadingWithOriginVector(){
        int[] resultante = {0, 0};
        assertEquals(null, getTrackOrHeading(resultante));
    }
    @Test
    void AirborneVelocityMessageTestTrackOrHeadingWithFirstQuarter(){
        int[] resultante = {0, 15};
        assertEquals(0, getTrackOrHeading(resultante)[0]);
        resultante[0] = 15;
        resultante[1] = 0;
        assertEquals(Math.PI / 2., getTrackOrHeading(resultante)[0]);
        resultante[0] = 15;
        resultante[1] = 15;
        assertEquals(Math.PI / 4., getTrackOrHeading(resultante)[0]);
    }
    @Test
    void AirborneVelocityMessageTestTrackOrHeadingWithSecondQuarter(){
        int[] resultante = {15, -15};
        assertEquals((3 * Math.PI) / 4., getTrackOrHeading(resultante)[0]);
        resultante[0] = 0;
        resultante[1] = -15;
        assertEquals(Math.PI, getTrackOrHeading(resultante)[0]);
    }
    @Test
    void AirborneVelocityMessageTestTrackOrHeadingWithThirdQuarterAndFourthQuarter(){
        int[] resultante = {-15, -15};
        assertEquals((5 * Math.PI) / 4., getTrackOrHeading(resultante)[0]);
        resultante[1] = 0;
        assertEquals((3 * Math.PI) / 2., getTrackOrHeading(resultante)[0]);

        resultante[0] = -2;
        resultante[1] = -4;
        assertEquals(3.6052, getTrackOrHeading(resultante)[0], 4);

        resultante[0] = -15;
        resultante[1] = 15;
        assertEquals(5.4977, getTrackOrHeading(resultante)[0], 4);
    }
    @Test
    void AirborneVelocityMessageTestIncorrectSpeed(){
        byte[] byteList1 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X99, 0X04, 0X00, (byte)0X80, 0X20, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes1 = new ByteString(byteList1);
        assertEquals(null, AirborneVelocityMessage.of(new RawMessage(0, bytes1)));

        byte[] byteList2 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X99, 0X04, 0X01, (byte)0X80, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes2 = new ByteString(byteList2);
        assertEquals(null, AirborneVelocityMessage.of(new RawMessage(0, bytes2)));

        byte[] byteList3 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X99, 0X04, 0X01, (byte)0X80, 0X20, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes3 = new ByteString(byteList3);
        assertEquals(null, AirborneVelocityMessage.of(new RawMessage(0, bytes3)));

        byte[] byteList4 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X9B, 0X04, 0X00, (byte)0X80, 0X00, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes4 = new ByteString(byteList4);
        assertEquals(null, AirborneVelocityMessage.of(new RawMessage(0, bytes4)));

    }
    @Test
    void AirborneVelocityTestWithCorrectValueSpeed(){
        byte[] byteList1 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X99, 0X04, 0X02, (byte)0X80, 0X40, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes1 = new ByteString(byteList1);
        assertEquals(Units.convert(Math.sqrt(2), Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), AirborneVelocityMessage.of(new RawMessage(0, bytes1)).speed(), 4);

        byte[] byteList2 = {(byte)0X8D, 0X4D, 0X22, 0X28, (byte)0X9B, 0X04, 0X00, (byte)0X80, 0X40, 0X00, 0X00, 0X00, 0X00, 0X00};
        ByteString bytes2 = new ByteString(byteList2);
        assertEquals(Units.convert(2, Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), AirborneVelocityMessage.of(new RawMessage(0, bytes1)).speed(), 4);
    }
}

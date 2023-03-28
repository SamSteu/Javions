/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Units;
import org.junit.jupiter.api.Test;

class AirborneVelocityMessageTest {
    @Test
    void AirborneVelocityMessageTestWithValues(){
        byte[] byteList = {(byte)0X8D, 0X48, 0X50, 0X20, (byte)0X99, 0X44, 0X09, (byte)0X94, 0X08, 0X38, 0X17, 0X5B, 0X28, 0X4F};
        RawMessage message = new RawMessage(1000, new ByteString(byteList));
        System.out.println(AirborneVelocityMessage.of(message));
        //System.out.println(Units.convert(Math.atan2(-160, -9), Units.Angle.RADIAN, Units.Angle.DEGREE));
    }
}

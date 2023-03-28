/*
 *	Author:      Samuel Steullet
 *	Date:        25.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        25.03.2023
 */

import ch.epfl.javions.Bits;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;
import java.util.Vector;

public record AirborneVelocityMessage(long timeStampNs, IcaoAddress icaoAddress, double speed, double trackOrHeading) implements Message {
    /**
     * @param timeStampNs : time of the message in nanoseconds
     * @param icaoAddress : OACI address of the sender
     * @param speed of the plane in m/s
     * @param trackOrHeading : direction of the plane in radians
     * @throws NullPointerException if the OACI address is null
     * @throws IllegalArgumentException if timeStampNs, speed or trackOrHeading is negative
     */
    public AirborneVelocityMessage{
        Objects.requireNonNull(icaoAddress);
        if ((timeStampNs < 0) || (speed < 0) || (trackOrHeading < 0)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
    public static AirborneVelocityMessage of(RawMessage message){
        if (!(((message.bytes().byteAt(4) & 0b00000111) == 1) || ((message.bytes().byteAt(4) & 0b00000111) == 2) || ((message.bytes().byteAt(4) & 0b00000111) == 3) || ((message.bytes().byteAt(4) & 0b00000111) == 4))){
            return null;
        }
        byte sousType = (byte)Bits.extractUInt(message.payload(), 48, 3);
        int interestingPart = Bits.extractUInt(message.payload(), 21, 22);

        int[] horizontalVector = new int[2];
        int[] verticalVector = new int[2];

        switch (sousType){
            //movement given the ground :
            case 1 :
            case 2 :
                //Est or West :
                switch (Bits.extractUInt(interestingPart, 21, 1)) {
                    case 0:
                        horizontalVector[0] = ((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 11, 10))) - 1;
                        horizontalVector[1] = 0;
                        break;
                    case 1 :
                        horizontalVector[0] = -(((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 11, 10))) - 1);
                        horizontalVector[1] = 0;
                        break;
                }
                //North or South :
                switch (Bits.extractUInt(interestingPart, 10, 1)){
                    case 0 :
                        verticalVector[0] =  0;
                        verticalVector[1] = ((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 0, 10))) - 1;
                        break;
                    case 1 :
                        verticalVector[0] = 0;
                        verticalVector[1] = -(((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 0, 10))) - 1);
                        break;
                }
                int[] resultante = {horizontalVector[0] + verticalVector[0], horizontalVector[1] + verticalVector[1]};
                double angleGround = 0;
                if ((resultante[0] == 0) && (resultante[1] == 0)){
                    return null;
                }

                if (resultante[1] < 0){
                    angleGround = -Math.atan2(resultante[1], resultante[0]) + (Math.PI / 2.);
                }
                else{
                    if ((resultante[0] >= 0) && (resultante[1] >= 0)){
                        angleGround = (Math.PI / 2.) - Math.atan2(resultante[1], resultante[0]);
                    }
                    else if ((resultante[0] < 0) && (resultante[1] >= 0)){
                        angleGround = (3 * Math.PI) / 2. + (Math.PI - Math.atan2(resultante[1], resultante[0]));
                        //angleGround = (2 * Math.PI) - Math.atan2(resultante[1], resultante[0]);
                    }
                }
                //double angleGround = Math.atan2(resultante[0], resultante[1]);
                double normeGround = Math.hypot(resultante[0], resultante[1]);

                //knots or 4 knots :
                switch (sousType){
                    case 1 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(normeGround, Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), angleGround);
                    case 2 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(normeGround / 4., Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), angleGround);
                }
            //movement in the air :
            case 3 :
            case 4 :
                double speedAir = 0;
                double angleAir = 0;
                switch (Bits.extractUInt(interestingPart, 21, 1)){
                    case 1 :
                        angleAir = Integer.toUnsignedLong(Bits.extractUInt(interestingPart, 11, 10)) * Math.scalb(1, -10);
                        speedAir = Bits.extractUInt(interestingPart, 0, 10);
                        break;
                    default :
                        return null;
                }
                switch (sousType){
                    case 3 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(speedAir, Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), Units.convert(angleAir, Units.Angle.TURN, Units.Angle.RADIAN));
                    case 4 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(speedAir / 4., Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), Units.convert(angleAir, Units.Angle.TURN, Units.Angle.RADIAN));
                }
            default :
                return null;
        }
    }
    @Override
    public long timeStampNs() {return timeStampNs;}

    @Override
    public IcaoAddress icaoAddress() {return icaoAddress;}

    public String toString(){
        return "AirborneVelocityMessage[timeStampNs=" + timeStampNs + ",\n" +
                "icaoAddress=" + icaoAddress + ",\n" +
                "speed=" + speed + ",\n" +
                "trackOrHeading=" + trackOrHeading + "]";
    }
}

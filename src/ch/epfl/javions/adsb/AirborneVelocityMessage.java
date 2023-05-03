/*
 *	Author:      Samuel Steullet
 *	Date:        25.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        25.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;
import java.util.Vector;

public record AirborneVelocityMessage(long timeStampNs, IcaoAddress icaoAddress, double speed, double trackOrHeading) implements Message {
    private final static int SIZE_OF_INTERESTING_PART = 10;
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
        Preconditions.checkArgument(!((timeStampNs < 0) || (speed < 0) || (trackOrHeading < 0)));
    }

    /**
     * @param message to test if it is a speed message
     * @return an AirborneVelocityMessage if the speed message is valid
     * @return null if the speed message is invalid
     */
    public static AirborneVelocityMessage of(RawMessage message){
        //checks that the typeCode is correct (19) :
        if (message.typeCode() != 19){return null;}
        //if the 3 bits at right of the typeCode are not 1, 2, 3 or 4, return null :
        if (!(((message.bytes().byteAt(4) & 0b00000111) == 1) || ((message.bytes().byteAt(4) & 0b00000111) == 2) || ((message.bytes().byteAt(4) & 0b00000111) == 3) || ((message.bytes().byteAt(4) & 0b00000111) == 4))){
            return null;
        }
        //extracts the under-type (3 bits at right of the typeCode) and the part of the message that will be useful :
        byte sousType = (byte)Bits.extractUInt(message.payload(), 48, 3);
        int interestingPart = Bits.extractUInt(message.payload(), 21, 22);

        //creates the horizontal vector (Est, West) and the vertical vector (North, South) :
        int[] horizontalVector = new int[2];
        int[] verticalVector = new int[2];

        switch (sousType){
            //movement given the ground :
            case 1 :
            case 2 :
                //Checks that the speed in not 0 :
                if ((((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 11, SIZE_OF_INTERESTING_PART)) == 0) || (int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 0, SIZE_OF_INTERESTING_PART)) == 0)){
                    return null;
                }
                //Est or West (remove 1 from the components) :
                switch (Bits.extractUInt(interestingPart, 21, 1)) {     //DEW
                    //the horizontal vector must go from West to Est :
                    case 0:
                        horizontalVector[0] = ((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 11, SIZE_OF_INTERESTING_PART))) - 1;
                        horizontalVector[1] = 0;
                        break;
                    //the horizontal vector must go from Est to West :
                    case 1 :
                        horizontalVector[0] = -(((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 11, SIZE_OF_INTERESTING_PART))) - 1);
                        horizontalVector[1] = 0;
                        break;
                }
                //North or South (remove 1 from the components):
                switch (Bits.extractUInt(interestingPart, SIZE_OF_INTERESTING_PART, 1)){      //DNS
                    //the vertical vector must go from South to North :
                    case 0 :
                        verticalVector[0] =  0;
                        verticalVector[1] = ((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 0, SIZE_OF_INTERESTING_PART))) - 1;
                        break;
                    //the vertical vector must go from North to South :
                    case 1 :
                        verticalVector[0] = 0;
                        verticalVector[1] = -(((int)Integer.toUnsignedLong((int)Bits.extractUInt(interestingPart, 0, SIZE_OF_INTERESTING_PART))) - 1);
                        break;
                }
                //add the two vectors together to find the resulting vector :
                int[] resultante = {horizontalVector[0] + verticalVector[0], horizontalVector[1] + verticalVector[1]};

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
                //calculates the norm of the resulting vector (indicates the speed) :
                double normeGround = Math.hypot(resultante[0], resultante[1]);

                //knots or 4 knots :
                switch (sousType){
                    //if the under-type is 1, the norm is in knots and must be converted to m/s :
                    case 1 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(normeGround, Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), angleGround);
                    //if the under-type is 2, the norm is in 4 * knots and must be converted to m/s :
                    case 2 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(normeGround * 4., Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), angleGround);
                }
            //movement in the air :
            case 3 :
            case 4 :
                double speedAir = 0;
                double angleAir = 0;
                //the angle and speed can only be determined if the availability of the direction is equal to 1
                //if it is equal to 0, returns null :
                switch (Bits.extractUInt(interestingPart, 21, 1)){
                    case 1 :
                        //divides the unsigned direction by 2^10 (the result is in turn) and find the speed in the air :
                        angleAir = Integer.toUnsignedLong(Bits.extractUInt(interestingPart, 11, SIZE_OF_INTERESTING_PART)) * Math.scalb(1, -10);
                        speedAir = Bits.extractUInt(interestingPart, 0, SIZE_OF_INTERESTING_PART) - 1;
                        //checks if the speed is not null :
                        if (Bits.extractUInt(interestingPart, 0, SIZE_OF_INTERESTING_PART) == 0){
                            return null;
                        }
                        break;
                    default :
                        return null;
                }
                switch (sousType){
                    //if the under-type is 3, the norm is in knots and must be converted to m/s, the direction must be converted from turns to radians :
                    case 3 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(speedAir, Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), Units.convert(angleAir, Units.Angle.TURN, Units.Angle.RADIAN));
                    //if the under-type is 4, the norm is in 4 * knots and must be converted to m/s, the direction must be converted from turns to radians :
                    case 4 :
                        return new AirborneVelocityMessage(message.timeStampNs(), message.icaoAddress(), Units.convert(speedAir * 4., Units.Speed.KNOT, Units.Speed.METER_PER_SECOND), Units.convert(angleAir, Units.Angle.TURN, Units.Angle.RADIAN));
                }
            default :
                return null;
        }
    }
    @Override
    public long timeStampNs() {return timeStampNs;}

    @Override
    public IcaoAddress icaoAddress() {return icaoAddress;}
}

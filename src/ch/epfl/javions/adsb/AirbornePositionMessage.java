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

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.Units;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record AirbornePositionMessage(long timeStampNs, IcaoAddress icaoAddress, double altitude, int parity, double x, double y) implements Message {
    /**
     * @param timeStampNs : time of the message
     * @param icaoAddress : OACI address of the plane
     * @param altitude of the plane
     * @param parity of the message (0 or 1)
     * @param x : normalized longitude
     * @param y : normalized latitude
     * @throws IllegalArgumentException of the time is negative, x or y is not between 0 and 1 or if the parity is not 0 or 1
     * @throws NullPointerException if icaoAddress is null
     */
    public AirbornePositionMessage{
        Objects.requireNonNull(icaoAddress);
        Preconditions.checkArgument(!((timeStampNs < 0) || ((parity != 0) && (parity != 1)) || (x < 0) || (x >= 1) || (y < 0) || (y >= 1)));
    }

    /**
     * @param rawMessage to test if it is a position message
     * @return a AirbornePositionMessage if the message is valid or null if it isn't
     */
    public static AirbornePositionMessage of(RawMessage rawMessage){
        //returns null is the typeCode of the message is incorrect (must be 9-19 or 20-22) :
        if ((rawMessage.typeCode() != 9) && (rawMessage.typeCode() != 10) && (rawMessage.typeCode() != 11) &&
                (rawMessage.typeCode() != 12) && (rawMessage.typeCode() != 13) && (rawMessage.typeCode() != 14) &&
                (rawMessage.typeCode() != 15) && (rawMessage.typeCode() != 16) && (rawMessage.typeCode() != 17) &&
                (rawMessage.typeCode() != 18) && (rawMessage.typeCode() != 20) && (rawMessage.typeCode() != 21) &&
                (rawMessage.typeCode() != 22)){
            return null;
        }
        //Checks the altitude :
        int altitudeBrut = Bits.extractUInt(rawMessage.payload(), 36, 12);
        double altitudeReelle = 0;
        int Q = Bits.extractUInt(altitudeBrut, 4, 1);
        switch (Q){
            case 0 :
                //rearrangement of the bits for multiples of 500 foots :
                int multiple500Foots = (((((((((((((((Q << 1) | (Bits.extractUInt(altitudeBrut, 2, 1))) << 1)
                        | (Bits.extractUInt(altitudeBrut, 0, 1))) << 1) |
                        (Bits.extractUInt(altitudeBrut, 10, 1))) << 1) |
                        (Bits.extractUInt(altitudeBrut, 8, 1))) << 1) |
                        (Bits.extractUInt(altitudeBrut, 6, 1))) << 1) |
                        Bits.extractUInt(altitudeBrut, 5, 1)) << 1) |
                        (Bits.extractUInt(altitudeBrut, 3, 1))) << 1) |
                        (Bits.extractUInt(altitudeBrut, 1, 1));
                //rearrangement of the bits for multiples of 100 foots :
                int multiple100Foots = (((Bits.extractUInt(altitudeBrut, 11, 1) << 1) |
                        (Bits.extractUInt(altitudeBrut, 9, 1))) << 1) |
                        (Bits.extractUInt(altitudeBrut, 7, 1));
                //decode gray code :
                multiple500Foots = grayCode(multiple500Foots, 9);
                multiple100Foots = grayCode(multiple100Foots, 3);
                //invalide multiples :
                if ((multiple100Foots == 0) || (multiple100Foots == 5) || (multiple100Foots == 6)){
                    return null;
                }
                //replace by 7 if it is equal to 5 :
                else if (multiple100Foots == 7){
                    multiple100Foots = 5;
                }
                //replace the multiple of 100 foots by 6 - itself if the multiple of 500 foot is odd :
                if (multiple500Foots % 2 != 0){
                    multiple100Foots = 6 - multiple100Foots;
                }
                altitudeReelle = Units.convert(-1300 + (multiple500Foots * 500) + (multiple100Foots * 100), Units.Length.FOOT, Units.Length.METER);
                break;
            case 1 :
                int multiple25Foot = (Bits.extractUInt(altitudeBrut, 5, 7) << 4) | (Bits.extractUInt(altitudeBrut, 0, 4));
                altitudeReelle = Units.convert(-1000 + (25 * multiple25Foot), Units.Length.FOOT, Units.Length.METER);
        }

        return new AirbornePositionMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(), altitudeReelle,
                Bits.extractUInt(rawMessage.payload(), 34, 1), Math.scalb(Bits.extractUInt(rawMessage.payload(), 0, 17), -17),
                Math.scalb(Bits.extractUInt(rawMessage.payload(), 17, 17), -17));
    }

    /**
     * @param G : value of the code to decode using gray
     * @param n : number of time gray code must be applied (same number of bits G contains)
     * @return the decoded gray code
     */
    private static int grayCode(int G, int n){
        List<Integer> listShifted = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            listShifted.add(G >> i);
        }
        int newGValue = listShifted.get(0);
        for (int i = 1 ; i < listShifted.size() ; i++){
            newGValue = newGValue ^ listShifted.get(i);
        }
        return newGValue;
    }
    @Override
    public long timeStampNs() {
        return timeStampNs;
    }

    @Override
    public IcaoAddress icaoAddress() {
        return icaoAddress;
    }
    @Override
    public String toString(){
        return "AirbornePositionMessage[\n" +
                "timeStampNs=" + timeStampNs + ",\n" +
                "icaoAddress=" + icaoAddress + ",\n" +
                "altitude=" + altitude + ",\n" +
                "parity=" + parity + ",\n" +
                "x=" + x + ", y=" + y + "]";
    }
}

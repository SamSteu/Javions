/*
 *	Author:      Samuel Steullet
 *	Date:        10.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        10.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Bits;
import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.HexFormat;

public record RawMessage(long timeStampNs, ByteString bytes) {
    public final static int LENGTH = 14;
    public final static Crc24 CRC_24 = new Crc24(Crc24.GENERATOR);

    /**
     * @param timeStampNs : date in nanosecond of the message
     * @param bytes : message octets
     * @throws IllegalArgumentException if the time is negative or if the size of the messsage is not equal to 14
     */
    public RawMessage{
        Preconditions.checkArgument(timeStampNs >= 0);
        Preconditions.checkArgument(bytes.size() == LENGTH);
    }

    /**
     *
     * @param timeStampNs : time of the message
     * @param bytesList
     * @return a RawMessage with the timeStampNs and the byte list if the crc is equal to 0
     * if it is not equal to 0 it returns null
     * @throws IllegalArgumentException if the time is negative or if there isn't 14 bytes in the byteList
     */
    public static RawMessage of(long timeStampNs, byte[] bytesList){
        if (CRC_24.crc(bytesList) != 0){
            return null;
        }
        else {
            return new RawMessage(timeStampNs, new ByteString(bytesList));
        }
    }

    /**
     * @param byte0 : first byte of the message
     * @return 14 if the DF of the byte (5 big endian) is equal to 17
     * @return 0 if the DF is not equal to 17
     */
    public static int size(byte byte0){
        int DF = (byte0 >>> 3) & 0b00011111;
        if (DF == 17){
            return LENGTH;
        }
        else return 0;
    }

    /**
     * @param payload : message ME in a long
     * @return the typeCode of the message (5 big endian)
     */
    public static int typeCode(long payload){
        return Bits.extractUInt(payload, 51, 5);
    }

    /**
     * @return the DF attribute in the first octet
     */
    public int downLinkFormat(){return (bytes().byteAt(0) >>> 3) & 0b00011111;}

    /**
     * @return the ICAO address of the message (bytes 1-3)
     */
    public IcaoAddress icaoAddress(){
        return new IcaoAddress(HexFormat.of().toHexDigits((((bytes().byteAt(1) << 8) | (bytes().byteAt(2))) << 8) | (bytes().byteAt(3)), 6).toUpperCase());
    }

    /**
     * @return the ME attribute of the message
     */
    public long payload(){
        return bytes().bytesInRange(4, 11);
    }

    /**
     * @return the typeCode of the message
     */
    public int typeCode(){
        return (bytes().byteAt(4) >>> 3) & 0b00011111;
    }
}

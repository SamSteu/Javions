/*
 *	Author:      Samuel Steullet
 *	Date:        10.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        10.03.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.aircraft.IcaoAddress;

public record RawMessage(long timeStampNs, ByteString bytes) {
    public final static int LENGTH = 14;

    /**
     * @param timeStampNs : date in nanosecond of the message
     * @param bytes : message octets
     * @throws IllegalArgumentException if the time is negative or if the size of the messsage is not equal to 14
     */
    public RawMessage{
        if ((timeStampNs < 0) || (bytes.size() != LENGTH)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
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
        if ((timeStampNs < 0) || (bytesList.length != LENGTH)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        Crc24 crc = new Crc24(Crc24.GENERATOR);
        if (crc.crc(bytesList) != 0){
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
        return (int)(payload >>> 51) & 0b00011111;
    }

    /**
     * @return the DF attribute in the first octet
     */
    public int downLinkFormat(){
        return (bytes().byteAt(0) >>> 3) & 0b00011111;
    }

    /**
     * @return the ICAO address of the message (bytes 1-3)
     */
    public IcaoAddress icaoAddress(){
        //Integer.parseInt()
        return new IcaoAddress("%06X".formatted((((bytes().byteAt(1) << 8) | (bytes().byteAt(2))) << 8) | (bytes().byteAt(3)), 16).toUpperCase());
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
    public String toString(){
        return "RawMessage[timeStampNs=" + timeStampNs + ", bytes=" + bytes.toString() + "]";
    }
}

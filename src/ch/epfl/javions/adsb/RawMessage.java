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
    public RawMessage{
        if ((timeStampNs < 0) || (bytes.size() != LENGTH)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
    public static RawMessage of(long timeStampNs, byte[] bytes){
        Crc24 crc = new Crc24(Crc24.GENERATOR);
        if (crc.crc(bytes) != 0){
            return null;
        }
        else {
            return new RawMessage(timeStampNs, new ByteString(bytes));
        }
    }
    public static int size(byte byte0){
        int DF = (byte0 >>> 3) & 0b00011111;
        if (DF == 17){
            return LENGTH;
        }
        else return 0;
    }
    public static int typeCode(long payload){
        return (int)(payload >>> 45) & 0b00011111;
    }
    public int downLinkFormat(){
        return (bytes().byteAt(0) >>> 3) & 0b00011111;
    }
    public IcaoAddress icaoAddress(){
        return new IcaoAddress(Integer.toString((((bytes().byteAt(1) << 8) & (bytes().byteAt(2))) << 8) & (bytes().byteAt(3)), 16).toUpperCase());
    }
    public long payload(){
        return bytes().bytesInRange(4, 11);
    }
    public int typeCode(){
        return (bytes().byteAt(4) >>> 3) & 0b00011111;
    }
}

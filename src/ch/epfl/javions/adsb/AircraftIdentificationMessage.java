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
import ch.epfl.javions.ByteString;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record AircraftIdentificationMessage(long timeStampNs, IcaoAddress icaoAddress, int category, CallSign callSign) implements Message {
    public static final int SIZE_OF_CHARACTER = 6;
    public static final int START_OF_CATEGORY = 48;
    public static final int SIZE_OF_CATEGORY = 3;
    //Map to get the good values for the callSign :
    private final static Map<Integer, String> WORD_DICTIONNARY = new HashMap<Integer, String>(){{
        put(1, "A");put(2, "B");put(3, "C");put(4, "D");put(5, "E");put(6, "F");put(7, "G");put(8, "H");put(9, "I");
        put(10, "J");put(11, "K");put(12, "L");put(13, "M");put(14, "N");put(15, "O");put(16, "P");put(17, "Q");put(18, "R");
        put(19, "S");put(20, "T");put(21, "U");put(22, "V");put(23, "W");put(24, "X");put(25, "Y");put(26, "Z");put(48, "0");
        put(49, "1");put(50, "2");put(51, "3");put(52, "4");put(53, "5");put(54, "6");put(55, "7");put(56, "8");put(57, "9");
        put(32, " ");
    }};
    /**
     * @param timeStampNs : time of the message
     * @param icaoAddress : ICAO address of the plane
     * @param category of the plane
     * @param callSign of the plane
     * @throws NullPointerException if the icaoAddress or of the callsign is null
     * @throws IllegalArgumentException if the time is negative
     */
    public AircraftIdentificationMessage{
        Objects.requireNonNull(icaoAddress);
        Objects.requireNonNull(callSign);
        Preconditions.checkArgument(!(timeStampNs < 0));
    }

    /**
     * @param rawMessage to test if it is a identification message
     * @return an AircraftIdentificationMessage or null depending on the validity of the message
     */
    public static AircraftIdentificationMessage of(RawMessage rawMessage){
        //checks the typeCode (must be 1, 2, 3 or 4) :
        if ((rawMessage.typeCode() != 1) && (rawMessage.typeCode() != 2) && (rawMessage.typeCode() != 3) && (rawMessage.typeCode() != 4)){
            return null;
        }
        //create the callSign string :
        String callSignMessage = "";
        for (int i = 42 ; i  >= 0 ; i -= SIZE_OF_CHARACTER){
            if (WORD_DICTIONNARY.containsKey(Bits.extractUInt(rawMessage.payload(), i, SIZE_OF_CHARACTER))){
                //don't show the space characters :
                if (WORD_DICTIONNARY.get(Bits.extractUInt(rawMessage.payload(), i, SIZE_OF_CHARACTER)) != " "){
                    callSignMessage += WORD_DICTIONNARY.get(Bits.extractUInt(rawMessage.payload(), i, SIZE_OF_CHARACTER));
                }
            }
            //returns null if one of the key is invalid :
            else return null;
        }
        return new AircraftIdentificationMessage(rawMessage.timeStampNs(), rawMessage.icaoAddress(), (14 - rawMessage.typeCode()) * 16 + Bits.extractUInt(rawMessage.payload(), START_OF_CATEGORY, SIZE_OF_CATEGORY), new CallSign(callSignMessage));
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
        return "AircraftIdentificationMessage[\n" +
                "timeStampNs=" + timeStampNs + ",\n" +
                "icaoAddress=" + icaoAddress.toString() + ",\n" +
                "category=" + category + ",\n" +
                "callSign=CallSign[string=" + callSign.toString() + "]]";
    }
}

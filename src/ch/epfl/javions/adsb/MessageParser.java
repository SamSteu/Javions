
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        28.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

public class MessageParser {
    private MessageParser(){}

    /**
     * @param rawMessage to test
     * @return the good message type
     */
    public static Message parse(RawMessage rawMessage){
        if (AircraftIdentificationMessage.of(rawMessage) != null){
            return AircraftIdentificationMessage.of(rawMessage);
        }
        else if (AirbornePositionMessage.of(rawMessage) != null){
            return AirbornePositionMessage.of(rawMessage);
        }
        else if (AirborneVelocityMessage.of(rawMessage) != null){
            return AirborneVelocityMessage.of(rawMessage);
        }
        else return null;
    }
}
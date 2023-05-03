/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        28.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.AircraftStateSetter;

import java.util.Objects;

public class AircraftStateAccumulator <T extends AircraftStateSetter> {
    private Message lastPairMessage;
    private Message lastOddMessage;
    private final T setter;
    boolean mostRecentPair;

    /**
     * @param stateSetter to set the state of the plane that we want to track
     * @throws NullPointerException if the stateSetter is null
     */
    public AircraftStateAccumulator(T stateSetter){
        Objects.requireNonNull(stateSetter);
        this.setter = stateSetter;
    }
    public T stateSetter(){return setter;}

    /**
     * use the setter passed in the constructor to set the different characteristics of a certain plane
     * @param message to look at
     */
    public void update(Message message) {
        switch (message) {
            //if the message is a speed message, set the timeStampNs, the speed and the direction of the plane :
            case AirborneVelocityMessage aim:
                ((AircraftStateSetter) setter).setLastMessageTimeStampNs(aim.timeStampNs());
                ((AircraftStateSetter) setter).setVelocity(aim.speed());
                ((AircraftStateSetter) setter).setTrackOrHeading(aim.trackOrHeading());
                break;
            //if the message is a position message :
            case AirbornePositionMessage aim:
                //set the time :
                ((AircraftStateSetter) setter).setLastMessageTimeStampNs(aim.timeStampNs());
                //Set the actual message to the lastMessage in function of the parity of the message
                //and set a boolean to know if the last message sent was pair or odd :
                if (aim.parity() == 0) {
                    lastPairMessage = message;
                    mostRecentPair = true;
                } else if (aim.parity() == 1) {
                    lastOddMessage = message;
                    mostRecentPair = false;
                }
                //set the altitude of the plane :
                ((AircraftStateSetter) setter).setAltitude(aim.altitude());
                try {
                    //checks if at least 2 position message has been sent :
                    if (!((lastOddMessage == null) || (lastPairMessage == null))) {
                        //Checks that the difference between this message and the last message of different parity is less or equals
                        //then 10 seconds, if it is the case set the position of the plane using CprDecoder :
                        switch (aim.parity()) {
                            case 0:
                                if (((aim.timeStampNs() - lastOddMessage.timeStampNs()) / 1000000000.) <= 10) {
                                    if (CprDecoder.decodePosition(aim.x(), aim.y(), ((AirbornePositionMessage) lastOddMessage).x(), ((AirbornePositionMessage) lastOddMessage).y(), 0) != null){
                                        ((AircraftStateSetter) setter).setPosition(CprDecoder.decodePosition(aim.x(), aim.y(), ((AirbornePositionMessage) lastOddMessage).x(), ((AirbornePositionMessage) lastOddMessage).y(), 0));
                                    }
                                }
                                break;
                            case 1:
                                if ((((aim.timeStampNs() - lastPairMessage.timeStampNs()) / 1000000000.) <= 10)) {
                                    if (CprDecoder.decodePosition(((AirbornePositionMessage) lastPairMessage).x(), ((AirbornePositionMessage) lastPairMessage).y(), aim.x(), aim.y(), 1) != null){
                                        ((AircraftStateSetter) setter).setPosition(CprDecoder.decodePosition(((AirbornePositionMessage) lastPairMessage).x(), ((AirbornePositionMessage) lastPairMessage).y(), aim.x(), aim.y(), 1));
                                    }
                                }
                                break;
                        }
                    }
                } catch (IllegalArgumentException e) {((AircraftStateSetter) setter).setPosition(new GeoPos((int)Double.NaN, (int)Double.NaN));}
                break;
            //if the message is an identification message, set the category and the callSign of the plane :
            case AircraftIdentificationMessage aim:
                ((AircraftStateSetter) setter).setLastMessageTimeStampNs(aim.timeStampNs());
                ((AircraftStateSetter) setter).setCategory(aim.category());
                ((AircraftStateSetter) setter).setCallSign(aim.callSign());
                break;
            default:
                break;

        }
    }
}

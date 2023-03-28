/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.AircraftStateSetter;

import java.util.Objects;

public class AircraftStateAccumulator <T> {
    private Message lastPairMessage;
    private Message lastOddMessage;
    private T setter;
    boolean mostRecentPair;
    public AircraftStateAccumulator(T stateSetter){
        Objects.requireNonNull(stateSetter);
        this.setter = stateSetter;
    }
    public T stateSetter(){
        return setter;
    }
    public void update(Message message) {
        switch (message) {
            case AirborneVelocityMessage aim:
                ((AircraftStateSetter) setter).setLastMessageTimeStampNs(aim.timeStampNs());
                ((AircraftStateSetter) setter).setVelocity(aim.speed());
                ((AircraftStateSetter) setter).setTrackOrHeading(aim.trackOrHeading());
                break;
            case AirbornePositionMessage aim:
                if (aim.parity() == 0) {
                    lastPairMessage = message;
                    mostRecentPair = true;
                } else if (aim.parity() == 1) {
                    lastOddMessage = message;
                    mostRecentPair = false;
                }
                ((AircraftStateSetter) setter).setAltitude(aim.altitude());
                try {
                    if (!((lastOddMessage == null) || (lastPairMessage == null))) {
                        switch (aim.parity()) {
                            case 0:
                                if (((aim.timeStampNs() - lastOddMessage.timeStampNs()) / 1000000000.) <= 10) {
                                    ((AircraftStateSetter) setter).setPosition(CprDecoder.decodePosition(aim.x(), aim.y(), ((AirbornePositionMessage) lastOddMessage).x(), ((AirbornePositionMessage) lastOddMessage).y(), 0));
                                }
                                break;
                            case 1:
                                if ((((aim.timeStampNs() - lastPairMessage.timeStampNs()) / 1000000000.) <= 10)) {
                                    ((AircraftStateSetter) setter).setPosition(CprDecoder.decodePosition(((AirbornePositionMessage) lastPairMessage).x(), ((AirbornePositionMessage) lastPairMessage).y(), aim.x(), aim.y(), 1));
                                }
                                break;
                        }
                    }
                } catch (IllegalArgumentException e) {
                }
                break;
            case AircraftIdentificationMessage aim:
                ((AircraftStateSetter) setter).setCategory(aim.category());
                ((AircraftStateSetter) setter).setCallSign(aim.callSign());
                break;
            default:
                break;

        }
    }
}

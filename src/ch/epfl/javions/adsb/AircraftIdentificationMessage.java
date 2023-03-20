/*
 *	Author:      Samuel Steullet
 *	Date:        16.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        16.03.2023
 */

import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.IcaoAddress;

import java.util.Objects;
/*
public record AircraftIdentificationMessage(long timeStampNs, IcaoAddress icaoAddress, int category, CallSign callSign) implements Message {
    public AircraftIdentificationMessage{
        Objects.requireNonNull(icaoAddress);
        Objects.requireNonNull(callSign);
        if (timeStampNs < 0){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
    public static AircraftIdentificationMessage of(RawMessage rawMessage){

    }
    @Override
    public long timeStampNs() {
        return 0;
    }

    @Override
    public IcaoAddress icaoAddress() {
        return null;
    }
}*/

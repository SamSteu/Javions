/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        11.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.aircraft.IcaoAddress;

public interface Message {
    /**
     * @return the time in nano-second
     */
    long timeStampNs();

    /**
     * @return the ICAO address from the message
     */
    IcaoAddress icaoAddress();
}

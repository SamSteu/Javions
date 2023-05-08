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

import ch.epfl.javions.GeoPos;

public interface AircraftStateSetter {
    /**
     * change the date from the last message received to timeStampNs
     * @param timeStampNs : new date
     */
    void setLastMessageTimeStampNs(long timeStampNs);

    /**
     * change the category of a plane
     * @param category : new category
     */
    void setCategory(int category);

    /**
     * change the callsign of an plane
     * @param callSign : new callSign
     */
    void setCallSign(CallSign callSign);

    /**
     * change the position of the plane
     * @param position : new position
     */
    void setPosition(GeoPos position);

    /**
     * change the altitude of the plane
     * @param altitude : new altitude
     */
    void setAltitude(double altitude);

    /**
     * change the speed of the plane
     *
     * @param velocity : new speed
     * @return
     */
    void setVelocity(double velocity);

    /**
     * change the direction of the plane
     * @param trackOrHeading : new direction
     */
    void setTrackOrHeading(double trackOrHeading);
}

/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        26.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import java.util.Objects;

public record AircraftData(AircraftRegistration registration, AircraftTypeDesignator typeDesignator,
                           String model, AircraftDescription description, WakeTurbulenceCategory wakeTurbulenceCategory) {
    /**
     * @param registration : plane number
     * @param typeDesignator of the plane
     * @param model of the plane
     * @param description : gives aeroplane's type, the number of engines and
     * @param wakeTurbulenceCategory : indication of turbulence around the plane
     * @throws NullPointerException if one of the argument is null
     */
    public AircraftData{
        Objects.requireNonNull(registration);
        Objects.requireNonNull(typeDesignator);
        Objects.requireNonNull(model);
        Objects.requireNonNull(description);
        Objects.requireNonNull(wakeTurbulenceCategory);
    }
}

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

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record AircraftRegistration(String string) {
    private final static Pattern NUM_PATTERN = Pattern.compile("[A-Z0-9 .?/_+-]+");

    /**
     * @param string : name of the file
     * @throws IllegalArgumentException of the string doesn't match the regex, empty string is not allowed
     */
    public AircraftRegistration {
        Preconditions.checkArgument(!(!NUM_PATTERN.matcher(string).matches() || string == ""));
    }
}

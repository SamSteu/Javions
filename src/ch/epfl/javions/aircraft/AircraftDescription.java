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

public record AircraftDescription(String string) {
    private final static Pattern NUM_PATTERN = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");

    /**
     * @param string : name of the file
     * @throws IllegalArgumentException if the string doesn't match the regex, empty string is allowed
     */
    public AircraftDescription {
        Preconditions.checkArgument((NUM_PATTERN.matcher(string).matches()) || (string == ""));
    }
}

/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record AircraftTypeDesignator(String string) {
    private static Pattern numPattern = Pattern.compile("[A-Z0-9]{2,4}");
    public AircraftTypeDesignator {
        Preconditions.checkArgument((numPattern.matcher(string).matches() || string == ""));
    }
}

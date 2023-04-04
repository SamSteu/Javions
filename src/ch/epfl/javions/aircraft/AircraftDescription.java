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

public record AircraftDescription(String string) {
    private final static Pattern numPattern = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");
    public AircraftDescription {
        Preconditions.checkArgument((numPattern.matcher(string).matches()) || (string == ""));
    }
}

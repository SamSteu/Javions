/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import java.util.regex.Pattern;

public record AircraftDescription(String string) {
    private static Pattern numPattern = Pattern.compile("[ABDGHLPRSTV-][0123468][EJPT-]");
    public AircraftDescription {
        if (!numPattern.matcher(string).matches() && string != "") {
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
}

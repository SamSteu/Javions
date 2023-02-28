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

public record AircraftRegistration(String string) {
    private static Pattern numPattern = Pattern.compile("[A-Z0-9 .?/_+-]+");
    public AircraftRegistration {
        if (!numPattern.matcher(string).matches() || string == "") {
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
}

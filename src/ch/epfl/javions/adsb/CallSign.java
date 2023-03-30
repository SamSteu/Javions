/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import java.util.regex.Pattern;

public record CallSign(String string) {
    private static Pattern numPattern = Pattern.compile("[A-Z0-9 ]{0,8}");

    /**
     * @param string of the callSign
     * @throws IllegalArgumentException if the string doesn't matches the regex
     */
    public CallSign {
        if (!numPattern.matcher(string).matches()) {
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
    public String toString(){return string;}
}

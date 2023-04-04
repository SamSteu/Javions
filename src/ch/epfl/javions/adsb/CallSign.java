/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record CallSign(String string) {
    private final static Pattern numPattern = Pattern.compile("[A-Z0-9 ]{0,8}");

    /**
     * @param string of the callSign
     * @throws IllegalArgumentException if the string doesn't matches the regex
     */
    public CallSign {
        Preconditions.checkArgument(numPattern.matcher(string).matches());
    }
    public String toString(){return string;}
}

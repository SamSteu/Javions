/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        26.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Preconditions;

import java.util.regex.Pattern;

public record CallSign(String string) {
    private final static Pattern NUM_PATTERN = Pattern.compile("[A-Z0-9 ]{0,8}");

    /**
     * @param string of the callSign
     * @throws IllegalArgumentException if the string doesn't matches the regex
     */
    public CallSign {
        Preconditions.checkArgument(NUM_PATTERN.matcher(string).matches());
    }
    @Override
    public String toString(){return string;}
}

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

public record IcaoAddress(String string) {
    private static Pattern numPattern = Pattern.compile(	"[0-9A-F]{6}");
    public IcaoAddress{
        if (!numPattern.matcher(string).matches() || string == ""){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
    }
    public String getString(){return string;}}

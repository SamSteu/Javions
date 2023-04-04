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

public record IcaoAddress(String string) {
    private final static Pattern numPattern = Pattern.compile(	"[0-9A-F]{6}");
    public IcaoAddress{
        Preconditions.checkArgument(!(!numPattern.matcher(string).matches() || string == ""));
    }
    public String getString(){return string;}}

/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */

public final class Preconditions {
    private Preconditions() {}
    public static void checkArgument(boolean shouldBeTrue){
        if (!shouldBeTrue){
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException();
            throw illegalArgumentException;
        }
    }
}

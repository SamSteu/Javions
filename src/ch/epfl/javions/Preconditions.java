/*
 *	Author:      Samuel Steullet
 *	Date:
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        21.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

public final class Preconditions {
    private Preconditions() {}

    /**
     * @param shouldBeTrue to be tested
     * @throws IllegalArgumentException if souldBeTrue is false
     */
    public static void checkArgument(boolean shouldBeTrue){
        if (!shouldBeTrue){
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException();
            throw illegalArgumentException;
        }
    }
}

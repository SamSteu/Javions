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


final public class Math2 {
    private Math2(){}

    /**
     * @param min value
     * @param v : value to test
     * @param max value
     * @return min if v <= min, max if v >= max and v otherwise
     * @throws IllegalArgumentException if min > max
     * */
    public static int clamp(int min, int v, int max){
        Preconditions.checkArgument(!(min > max));
        return Math.min(Math.max(min, v), max);
    }

    /**
     * @param x : value
     * @return the hyperbolic sinus of x
     */
    public static double asinh(double x){
        return Math.log(x + Math.hypot(1, x));
    }
}

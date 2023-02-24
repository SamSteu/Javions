/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */

final public class Math2 {
    private Math2(){}
    public static int clamp(int min, int v, int max){
        if (min > max){
            IllegalArgumentException illegalArgumentException = new IllegalArgumentException();
            throw illegalArgumentException;
        }
        if (v <= min){return min;}
        else if (v >= max){return max;}
        else return v;
    }
    public static double asinh(double x){
        return Math.log(x + Math.sqrt(1 + x*x));
    }
}

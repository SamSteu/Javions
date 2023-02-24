/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        21.02.2023
 */

public record Complex(double re, double im) {
    public double modulus() { return Math.hypot(re, im);}
    public Complex {  // constructeur compact
        if (Double.isNaN(re) || Double.isNaN(im))
            throw new IllegalArgumentException();
    }
}

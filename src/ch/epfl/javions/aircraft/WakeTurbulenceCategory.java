/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

public enum WakeTurbulenceCategory {
    LIGHT,
    MEDIUM,
    HEAVY,
    UNKNOWN;
    public static WakeTurbulenceCategory of(String s){
        switch(s){
            case "L" :
                return LIGHT;
            case "M" :
                return MEDIUM;
            case "H" :
                return HEAVY;
            default :
                return UNKNOWN;
        }
    }
}

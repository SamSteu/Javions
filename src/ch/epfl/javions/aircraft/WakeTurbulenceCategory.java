/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        26.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

public enum WakeTurbulenceCategory {
    LIGHT,
    MEDIUM,
    HEAVY,
    UNKNOWN;

    /**
     * @param s : string that indicates the turbulence's around the plane
     * @return the corresponding enum or UNKNOWN if it corresponds to nothing
     */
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

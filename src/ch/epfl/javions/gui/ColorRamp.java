/*
 *	Author:      Samuel Steullet
 *	Date:        28.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.04.2023
 */

import ch.epfl.javions.Preconditions;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * class used to represent a color gradiant. You can have a color based on the
 * colors entered the contructor by entering a number between 0 and 1 or use the
 * public constant that represents a color gradiant from blue to yellow (used in our
 * project)
 */
public final class ColorRamp {
    /**
     * attribute used in the project for the color gradiant of the altitude
     * it is an instance of this class with colors going from blue to yellow
     */
    public static final ColorRamp PLASMA = new ColorRamp(
            Color.valueOf("0x0d0887ff"), Color.valueOf("0x220690ff"),
            Color.valueOf("0x320597ff"), Color.valueOf("0x40049dff"),
            Color.valueOf("0x4e02a2ff"), Color.valueOf("0x5b01a5ff"),
            Color.valueOf("0x6800a8ff"), Color.valueOf("0x7501a8ff"),
            Color.valueOf("0x8104a7ff"), Color.valueOf("0x8d0ba5ff"),
            Color.valueOf("0x9814a0ff"), Color.valueOf("0xa31d9aff"),
            Color.valueOf("0xad2693ff"), Color.valueOf("0xb6308bff"),
            Color.valueOf("0xbf3984ff"), Color.valueOf("0xc7427cff"),
            Color.valueOf("0xcf4c74ff"), Color.valueOf("0xd6556dff"),
            Color.valueOf("0xdd5e66ff"), Color.valueOf("0xe3685fff"),
            Color.valueOf("0xe97258ff"), Color.valueOf("0xee7c51ff"),
            Color.valueOf("0xf3874aff"), Color.valueOf("0xf79243ff"),
            Color.valueOf("0xfa9d3bff"), Color.valueOf("0xfca935ff"),
            Color.valueOf("0xfdb52eff"), Color.valueOf("0xfdc229ff"),
            Color.valueOf("0xfccf25ff"), Color.valueOf("0xf9dd24ff"),
            Color.valueOf("0xf5eb27ff"), Color.valueOf("0xf0f921ff"));
    private LinkedHashMap<Double, Color> colorMap;
    private final double distanceBetweenColor;
    private final int numberOfColor;
    private static final int MIN_NUMBER_COLOR = 2;

    /**
     * space all the colors entered in argument in the value of a map, connect these colors to
     * numbers equally spaced between 0 and 1. The first color will be connected to 0 and the last
     * color will be connected to 1
     * @param color : enter the different colors
     * @throws IllegalArgumentException if the number of color is smaller than 2
     */
    public ColorRamp(Color... color){
        numberOfColor = color.length;
        Preconditions.checkArgument(numberOfColor >= MIN_NUMBER_COLOR);
        distanceBetweenColor = 1 / (double)(numberOfColor - 1);
        colorMap = new LinkedHashMap<>(numberOfColor, 0.75f, false);
        double number = 0;
        //add color and number corresponding to the map :
        for (Color c : color){
            colorMap.put(number, c);
            number += distanceBetweenColor;
        }
    }

    /**
     * if the number is between 2 numbers in the color map, takes a mix of these
     * two colors with the right proportions and return it. If the number is smaller than 0,
     * returns the first color and if the number is bigger than 1 returns the last color
     * @param number to get color
     * @return the mix of color according to the number
     */
    public Color at(double number){
        Iterator<Map.Entry<Double, Color>> iterator = colorMap.entrySet().iterator();
        //if number is smaller than 0, return the first color :
        if (number < 0){
            return colorMap.get(iterator.next());
        }
        //if the number is bigger than 1, return the last color :
        else if (number >= 1){
            Color c = null;
            for (int i = 0 ; i < numberOfColor ; i++){
                if (i == numberOfColor - 1){
                    c = iterator.next().getValue();
                }
                else iterator.next();
            }
            return c;
        }
        double pourcentCloseOfFirstColor = 0;
        double firstColorNumber = 0;
        while (iterator.hasNext()){
            double v = iterator.next().getKey();
            if (v <= number && number <= v + distanceBetweenColor){
                pourcentCloseOfFirstColor =  (number - v) / distanceBetweenColor;
                firstColorNumber = v;
                break;
            }
        }
        return colorMap.get(firstColorNumber).interpolate(colorMap.get(firstColorNumber + distanceBetweenColor), 1 - pourcentCloseOfFirstColor);
    }
}

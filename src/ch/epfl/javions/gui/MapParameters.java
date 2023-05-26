/*
 *	Author:      Samuel Steullet
 *	Date:        26.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        26.04.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Math2;
import ch.epfl.javions.Preconditions;
import javafx.beans.property.*;

import java.util.Vector;

/**
 * class that represents the visible part of the map, it contains a zoom property,
 * a property for the x position of the top left corner of the visible map and for
 * the y position of the top left corner of the visible map
 */
public final class MapParameters {
    private IntegerProperty zoom;
    private DoubleProperty minX;        //minX and minY are the coordinates of the up left corner
    private DoubleProperty minY;
    private static final int MIN_ZOOM_LEVEL = 6;
    private static final int MAX_ZOOM_LEVEL = 19;

    /**
     * @param zoom of the map
     * @param minX : coordinate x of the top left corner of the map
     * @param minY : coordinate y of the top left corner of the map
     * @throws IllegalArgumentException if the zoom is smaller than 6 or bigger than 19
     */
    public MapParameters(int zoom, double minX, double minY){
        Preconditions.checkArgument((zoom >= MIN_ZOOM_LEVEL) && (zoom <= MAX_ZOOM_LEVEL));
        this.zoom = new SimpleIntegerProperty(zoom);
        this.minX = new SimpleDoubleProperty(minX);
        this.minY = new SimpleDoubleProperty(minY);
    }

    /**
     * if the new zoom is smaller than 6, set the zoom to 6
     * if the new zoom is bigger than 19, set the zoom to 19
     * else set the zoom to the zoom value added to the deltaZoom
     * change the minX and minY to keep the top left corner at the same place
     * @param deltaZoom to be added to the actual zoom
     * @throws IllegalArgumentException if min is bigger than max
     */
    public void changeZoomLevel(int deltaZoom){
        Math2.clamp(MIN_ZOOM_LEVEL, zoom.get() + deltaZoom, MAX_ZOOM_LEVEL);
        zoom.set(zoom.get() + deltaZoom);
        if (deltaZoom > 0){
            scroll(minX.get(), minY.get());
        }
        else if (deltaZoom < 0){
            scroll(-minX.get() / 2., -minY.get() / 2.);
        }
    }

    /**
     * translate the top left corner from its initial position to it's initial position added to the
     * vector components passed in argument
     * @param x component of the vector
     * @param y component of the vector
     */
    public void scroll(double x, double y){
        minX.set(minX.get() + x);
        minY.set(minY.get() + y);
    }

    /**
     * @return the zoom property in readOnly mode
     */
    public ReadOnlyIntegerProperty zoomProperty(){
        return zoom;
    }

    /**
     * @return the value of zoom
     */
    public int getZoom(){
        return zoom.get();
    }

    /**
     * @return the minX property in readOnly mode
     */
    public ReadOnlyDoubleProperty minXProperty(){
        return minX;
    }

    /**
     * @return the value of minX
     */
    public double getMinX(){
        return minX.get();
    }

    /**
     * @return the minY property in readOnly mode
     */
    public ReadOnlyDoubleProperty minYProperty(){
        return minY;
    }

    /**
     * @return the value of minY
     */
    public double getMinY(){
        return minY.get();
    }
}

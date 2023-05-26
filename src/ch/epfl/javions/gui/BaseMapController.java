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

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Math2;
import ch.epfl.javions.WebMercator;
import javafx.application.Platform;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

import java.io.IOException;

/**
 * class that take care of the display and interaction with the base map
 */
public final class BaseMapController {
    private TileManager tileManager;
    private Pane pane;
    private Canvas canvas;
    private boolean redrawNeeded;
    private static final int MIN_ZOOM_LEVEL = 6;
    private static final int MAX_ZOOM_LEVEL = 19;
    private static final int TILE_SIZE = 256;
    private ObjectProperty<Point2D> positionMouseLastTimePressed;
    private MapParameters mapParameters;

    /**
     * sets all the bindings necessary (redraw, width and height of the pane,
     * scroll, mouse pressed/released/dragged and on the map parameters)
     * @param manager : tile manager that we use to get the image of the right tiles
     * @param parameters of the map
     */
    public BaseMapController(TileManager manager, MapParameters parameters){
        tileManager = manager;
        mapParameters = parameters;
        redrawNeeded = false;
        positionMouseLastTimePressed = new SimpleObjectProperty<>();

        //set the canvas as children to pane :
        canvas = new Canvas();
        pane = new Pane(canvas);
        //bind canvas and pane :
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());

        //call redrawIfNeeded maximum 60 times per second :
        canvas.sceneProperty().addListener((p, oldS, newS) -> {
            assert oldS == null;
            newS.addPreLayoutPulseListener(this::redrawIfNeeded);
        });

        //set on scroll event :
        LongProperty minScrollTime = new SimpleLongProperty();
        pane.setOnScroll(e -> {
            int zoomDelta = (int) Math.signum(e.getDeltaY());
            if (zoomDelta == 0) return;

            long currentTime = System.currentTimeMillis();
            if (currentTime < minScrollTime.get()) return;
            minScrollTime.set(currentTime + 200);

            if (Math2.clamp(MIN_ZOOM_LEVEL, parameters.getZoom() + zoomDelta, MAX_ZOOM_LEVEL) != parameters.getZoom()){
                mapParameters.scroll(e.getX(), e.getY());
                mapParameters.changeZoomLevel(zoomDelta);
                mapParameters.scroll(-pane.getWidth() / 2., -pane.getHeight() / 2.);
            }
        });

        //set on mouse pressed :
        pane.setOnMousePressed(e -> positionMouseLastTimePressed.set(new Point2D(e.getX(), e.getY())));

        //set on released :
        pane.setOnMouseReleased(e -> positionMouseLastTimePressed.set(null));

        //set on dragged :
        pane.setOnMouseDragged(e -> {
            mapParameters.scroll(positionMouseLastTimePressed.get().getX() - e.getX(), positionMouseLastTimePressed.get().getY() - e.getY());
            positionMouseLastTimePressed.set(new Point2D(e.getX(), e.getY()));
        });

        //add listeners :
        mapParameters.zoomProperty().addListener((o, Ov, Nv) -> redrawOnNextPulse());
        mapParameters.minXProperty().addListener((o, Ov, Nv) -> redrawOnNextPulse());
        mapParameters.minYProperty().addListener((o, Ov, Nv) -> redrawOnNextPulse());
        pane.widthProperty().addListener((o, oV, nV) -> redrawOnNextPulse());
        pane.heightProperty().addListener((o, oV, nV) -> redrawOnNextPulse());
    }


    /**
     * @return the pane of the map
     */

    public Pane pane(){
        GraphicsContext graphicsContext = canvas.getGraphicsContext2D();
        for (int width = Math.floorDiv((int)mapParameters.getMinX(), TILE_SIZE) ; width <= Math.floorDiv((int)(mapParameters.getMinX() + pane.getWidth()), TILE_SIZE); width++){
            for (int height = Math.floorDiv((int)mapParameters.getMinY(), TILE_SIZE) ; height <= Math.floorDiv((int)(mapParameters.getMinY() + pane.getHeight()), TILE_SIZE) ; height++){
                try{
                    Image newTileImage = tileManager.imageForTileAt(new TileManager.TileId(mapParameters.getZoom(), width, height));
                    graphicsContext.drawImage(newTileImage, (width * TILE_SIZE) - mapParameters.getMinX(), (height * TILE_SIZE) - mapParameters.getMinY());
                }catch (IOException e){}
                catch (IllegalArgumentException e){};
            }
        }
        return pane;
    }


    /**
     * scroll the map to center the position
     * @param position to be centered
     */
    public void centerOn(GeoPos position){
        double xInTopLeft = WebMercator.x(mapParameters.getZoom(), position.longitude()) - pane.getWidth() / 2d;
        double yInTopLeft = WebMercator.y(mapParameters.getZoom(), position.latitude()) - pane.getHeight() / 2d;
        mapParameters.scroll(xInTopLeft - mapParameters.getMinX(), yInTopLeft - mapParameters.getMinY());
    }

    /**
     * draw the map if needed
     */
    private void redrawIfNeeded() {
        if (!redrawNeeded) return;
        redrawNeeded = false;
        pane();
    }

    /**
     * put the boolean redrawIfNeeded to true and request the next pulse
     */
    private void redrawOnNextPulse() {
        redrawNeeded = true;
        Platform.requestNextPulse();
    }
}

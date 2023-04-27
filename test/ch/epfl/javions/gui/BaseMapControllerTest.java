/*
 *	Author:      Samuel Steullet
 *	Date:        26.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.04.2023
 */

import ch.epfl.javions.Units;
import ch.epfl.javions.WebMercator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

public final class BaseMapControllerTest extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        System.out.println(WebMercator.x(9, Units.convert(6.56725, Units.Angle.DEGREE, Units.Angle.RADIAN)) / 256.);
        System.out.println(WebMercator.y(9, Units.convert(46.2615, Units.Angle.DEGREE, Units.Angle.RADIAN)) / 256.);
        Path tileCache = Path.of("tile-cache");
        TileManager tm =
                new TileManager(tileCache, "tile.openstreetmap.org");
        MapParameters mp =
                new MapParameters(17, 17_389_327, 11_867_430);
        BaseMapController bmc = new BaseMapController(tm, mp);
        BorderPane root = new BorderPane(bmc.pane());
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }
}
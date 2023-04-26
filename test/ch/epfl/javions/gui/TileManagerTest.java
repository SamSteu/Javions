/*
 *	Author:      Samuel Steullet
 *	Date:        26.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.04.2023
 */

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;


class TileManagerTest {
    @Test
    void testTileManagerImageForTileAt() throws IOException {
        TileManager manager = new TileManager(Path.of("resources/Tiles"), "tile.openstreetmap.org");
        //manager.imageForTileAt(new TileManager.TileId(5, 20, 20));
        manager.imageForTileAt(new TileManager.TileId(17, 67927, 46357));

    }
}

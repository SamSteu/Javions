/*
 *	Author:      Samuel Steullet
 *	Date:        25.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        25.04.2023
 */


import ch.epfl.javions.Preconditions;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;

public final class TileManager {
    private static LinkedHashMap<TileId, Image> cachMemory;
    private final Path path;
    private final String nameServer;

    /**
     * initialize the cache map
     * @param path of the cache disc (resources/Tiles)
     * @param nameServer to get the tiles (tile.openstreetmap.org)
     */
    public TileManager(Path path, String nameServer){
        this.nameServer = nameServer;
        this.path = path;
        cachMemory = new LinkedHashMap<>(100, 0.75f, true);
    }
    public Image imageForTileAt(TileId tile) throws IOException {
        //search tile in cache :
        for (TileId tempTile : cachMemory.keySet()){
            if (tempTile.equals(tile)){
                return cachMemory.get(tempTile);
            }
        }
        if (!Files.exists(Path.of("resources").resolve(path))){
            Files.createDirectory(Path.of("resources").resolve(path));
        }
        //search tile in disc :
        if (Files.exists(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom))
                .resolve(Integer.toString(tile.x))
                .resolve(Integer.toString(tile.y)))){
            BufferedImage im = ImageIO.read(new File(new StringBuilder("resources/").append(path.toString())
                    .append(tile.zoom).append("/").append(tile.y).append("/").append(tile.x).append(".png").toString()));
            //add Image to the cach memory :
            addToCach(tile, SwingFXUtils.toFXImage(im, null));
            return SwingFXUtils.toFXImage(im, null);
        }else{
            //If the image is not in the cach and not in the disc memory, get it from the internet and
            //put it into the cach and into the disc memory :
            URL url = new URL(new StringBuilder("https://")
                    .append(nameServer)
                    .append("/").append(tile.zoom)
                    .append("/").append(tile.x)
                    .append("/").append(tile.y)
                    .append(".png").toString());
            URLConnection connection = url.openConnection();
            connection.setRequestProperty("User-Agent", "Javions");
            BufferedImage bufferedImage;
            try (InputStream i = connection.getInputStream()){
                byte[] byteListImage = i.readAllBytes();
                try (ByteArrayInputStream byteArray = new ByteArrayInputStream(byteListImage)){
                    bufferedImage = ImageIO.read(byteArray);
                }
                //write in the cach disc :
                //if the zoom path hasn't been created :
                if (!Files.exists(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom)))){
                    Files.createDirectory(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom)));
                    Files.createDirectory(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom)).resolve(Integer.toString(tile.y)));
                }
                //If the x path doesn't exists :
                else if (!Files.exists(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom)).resolve(Integer.toString(tile.y)))){
                    Files.createDirectory(Path.of("resources").resolve(path).resolve(Integer.toString(tile.zoom)).resolve(Integer.toString(tile.y)));
                }
            }
            //create png file :
            File outputFile = new File(new StringBuilder("resources/").append(path).append("/").append(tile.zoom)
                    .append("/").append(tile.y).append("/").append(tile.x).append(".png").toString());
            ImageIO.write(bufferedImage, "png", outputFile);

            //put in the cach memory :
            addToCach(tile, SwingFXUtils.toFXImage(bufferedImage, null));
            return SwingFXUtils.toFXImage(bufferedImage, null);
        }
    }
    private void addToCach(TileId tile, Image image){
        if (cachMemory.size() < 100){
            cachMemory.put(tile, image);
        }
        else{
            cachMemory.remove(cachMemory.entrySet().iterator().next().getKey());
            cachMemory.put(tile, image);
        }
    }
    public record TileId(int zoom, int x, int y){
        public TileId{
            Preconditions.checkArgument(isValid(zoom, x, y));
        }
        /**
         * @param givenZoom of the tile
         * @param givenX : coord x of the tile
         * @param givenY : coord y of th time
         * @return true if the given zoom, x and y correspond to a tile
         */
        public static boolean  isValid(int givenZoom, int givenX, int givenY){
            if (givenZoom > 19){return false;}
            int numberTile = 1 << givenZoom;
            return ((givenX <= numberTile) && (givenY <= numberTile));
        }
        @Override
        public boolean equals(Object o){
            if (!(o instanceof TileId)){
                return false;
            }
            return (((TileId) o).x == x) && (((TileId)o).y == y) && (((TileId)o).zoom == zoom);
        }
    }
}

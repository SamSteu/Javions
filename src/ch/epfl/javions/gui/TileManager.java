/*
 *	Author:      Samuel Steullet
 *	Date:        25.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        25.04.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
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

/**
 * class that obtains the tiles on internet, in the cache or in the disk and store it in the
 * cache and in the disk
 */
public final class TileManager {
    private static LinkedHashMap<TileId, Image> cachMemory;
    private final Path path;
    private final String nameServer;
    private static final int MAX_ZOOM_LEVEL = 19;
    private static final int MIN_ZOOM_LEVEL = 6;
    private static final int MAX_CACHE_SIZE = 100;

    /**
     * initialize the cache map
     * @param path of the cache disc (resources/Tiles)
     * @param nameServer to get the tiles (tile.openstreetmap.org)
     */
    public TileManager(Path path, String nameServer){
        this.nameServer = nameServer;
        this.path = path;
        cachMemory = new LinkedHashMap<>(MAX_CACHE_SIZE, 0.75f, true);
    }

    /**
     * search the tile in the cache, if it finds in it, return the image. If the tile is not
     * in the cache, search it in the disk, if it is found, put it in the cache and return the image. If the tile is
     * not in the cache and not in the disk, search it on the internet, put in in the cache, in the disk
     * and return the image
     * @param tile to find
     * @return the image corresponding to the tile
     * @throws IOException
     */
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
            BufferedImage im = ImageIO.read(new File(new StringBuilder("resources/").append(path)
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
            }
            //write in the cach disc :
            //create png file :
            String pathName = new StringBuilder("resources/").append(path).append("/").append(tile.zoom)
                    .append("/").append(tile.y).append("/").append(tile.x).append(".png").toString();
            File outputFile = new File(pathName);

            if (outputFile.getParentFile().mkdirs()){
                ImageIO.write(bufferedImage, "png", outputFile);
            }

            //put in the cach memory :
            addToCach(tile, SwingFXUtils.toFXImage(bufferedImage, null));
            return SwingFXUtils.toFXImage(bufferedImage, null);
        }
    }

    /**
     * add the tile and it's corresponding image to the cache if the cache size is smaller than 100,
     * else remove the last image placed in the cache and the add the new one
     * @param tile to be added
     * @param image corresponding to the tile
     */
    private void addToCach(TileId tile, Image image){
        if (cachMemory.size() < MAX_CACHE_SIZE){
            cachMemory.put(tile, image);
        }
        else{
            cachMemory.remove(cachMemory.entrySet().iterator().next().getKey());
            cachMemory.put(tile, image);
        }
    }

    /**
     * record that represents a tile using it's zoom, x and y position
     * @param zoom of the tile
     * @param x position of the tile
     * @param y position of the tile
     */
    public record TileId(int zoom, int x, int y){
        /**
         *
         * @param zoom of the tile
         * @param x position of the tile
         * @param y position of the tile
         * @throws IllegalArgumentException if the combination of zoom, x and y is invalid
         */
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
            if (givenZoom > MAX_ZOOM_LEVEL || givenZoom < MIN_ZOOM_LEVEL){return false;}
            int numberTile = 1 << givenZoom;
            return ((givenX <= numberTile) && (givenY <= numberTile));
        }

        /**
         * @param o   the reference object with which to compare.
         * @return true if the object o equals this tile
         */
        @Override
        public boolean equals(Object o){
            if (!(o instanceof TileId)){
                return false;
            }
            return (((TileId) o).x == x) && (((TileId)o).y == y) && (((TileId)o).zoom == zoom);
        }
    }
}

/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions.aircraft;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import java.io.*;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.zip.ZipFile;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class AircraftDatabase {
    private String fileName;
    public AircraftDatabase(String fileName){
        Objects.requireNonNull(fileName);
        this.fileName = fileName;
    }

    public AircraftData get(IcaoAddress address) throws IOException {
        String aircraftFile = getClass().getResource(fileName).getFile();
        aircraftFile = URLDecoder.decode(aircraftFile, UTF_8);
        try (ZipFile zip = new ZipFile(aircraftFile); InputStream stream = zip.getInputStream(zip.getEntry("00.csv"))
             ; Reader reader = new InputStreamReader(stream, UTF_8); BufferedReader bufferedReader = new BufferedReader(reader)){
            String line = "";
            while ((line = bufferedReader.readLine()) != null){
                System.out.println(line);
            }
        }
        return null;
    }
}

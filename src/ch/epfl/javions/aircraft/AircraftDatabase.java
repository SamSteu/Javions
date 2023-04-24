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

import java.io.*;
import java.net.URLDecoder;
import java.util.Objects;
import java.util.zip.ZipFile;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class AircraftDatabase {
    private final String fileName;

    /**
     * @param fileName to read
     * @throws NullPointerException if fileName is null
     */
    public AircraftDatabase(String fileName) {
        Objects.requireNonNull(fileName);
        this.fileName = fileName;
    }

    /**
     * @param address of the plane to search
     * @return the AircraftData of the plane with the icao address
     * @throws IOException
     */
    public AircraftData get(IcaoAddress address) throws IOException {
        //String aircraftFile = getClass().getResource("/" + fileName.split("/", -1)[fileName.split("/", -1).length - 1]).getFile();
        //String aircraftFile = "/" + fileName.split("/", -1)[fileName.split("/", -1).length - 1];
        String aircraftFile = URLDecoder.decode(fileName, UTF_8);
        String aircraftLine = "";
        //Take the 2 last elements
        String insideFileName = address.getString().charAt(4) + "" + address.getString().charAt(5) + ".csv";
        try (ZipFile zip = new ZipFile(aircraftFile); InputStream stream = zip.getInputStream(zip.getEntry(insideFileName))
             ; Reader reader = new InputStreamReader(stream, UTF_8); BufferedReader bufferedReader = new BufferedReader(reader)) {
            String line = "";
            boolean goAheadName = false;
            while (((line = bufferedReader.readLine()) != null) && (!goAheadName)) {
                if (address.getString().equals(line.split(",", -1)[0])) {
                    aircraftLine = line;
                    goAheadName = true;
                } else if (line.split(",", -1)[0].charAt(0) > address.getString().charAt(0)) {
                    goAheadName = true;
                }
            }
        }
        if (aircraftLine == ""){return null;}
        else {
            AircraftRegistration registration = new AircraftRegistration(aircraftLine.split(",", -1)[1]);
            AircraftTypeDesignator type  = new AircraftTypeDesignator(aircraftLine.split(",", -1)[2]);
            String model = aircraftLine.split(",", -1)[3];
            AircraftDescription description = new AircraftDescription(aircraftLine.split(",", -1)[4]);
            WakeTurbulenceCategory turbulence = WakeTurbulenceCategory.of(aircraftLine.split(",", -1)[5]);
            AircraftData returnedDataAicraft = new AircraftData(registration, type, model, description, turbulence);
            return returnedDataAicraft;
        }
    }
}

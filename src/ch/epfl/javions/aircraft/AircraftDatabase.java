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
        this.fileName = Objects.requireNonNull(fileName);
    }

    /**
     * @param address of the plane to search
     * @return the AircraftData of the plane with the icao address
     * @throws IOException
     */
    public AircraftData get(IcaoAddress address) throws IOException {
        //String aircraftFile = URLDecoder.decode(fileName, UTF_8);
        String aircraftLine = "";
        String line = "";
        //Take the 2 last elements
        String insideFileName = address.string().charAt(4) + "" + address.string().charAt(5) + ".csv";
        try (ZipFile zip = new ZipFile(fileName);
             InputStream stream = zip.getInputStream(zip.getEntry(insideFileName));
             Reader reader = new InputStreamReader(stream, UTF_8);
             BufferedReader bufferedReader = new BufferedReader(reader)) {

            while ((line = bufferedReader.readLine()) != null) {
                if (address.string().equals(line.substring(0, 6))) {
                    aircraftLine = line;
                    break;
                }
                else if (line.compareTo(address.string()) > 0){
                    return null;
                }
            }
        }
        if (aircraftLine.isEmpty()) {
            return null;
        } else {
            String[] splitedLine = aircraftLine.split(",", -1);
            AircraftRegistration registration = new AircraftRegistration(splitedLine[1]);
            AircraftTypeDesignator type = new AircraftTypeDesignator(splitedLine[2]);
            String model = splitedLine[3];
            AircraftDescription description = new AircraftDescription(splitedLine[4]);
            WakeTurbulenceCategory turbulence = WakeTurbulenceCategory.of(splitedLine[5]);
            AircraftData returnedDataAicraft = new AircraftData(registration, type, model, description, turbulence);
            return returnedDataAicraft;
        }
    }
}

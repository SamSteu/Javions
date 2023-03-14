/*
 *	Author:      Samuel Steullet
 *	Date:        14.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        14.03.2023
 */

import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.URLDecoder;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

import static java.nio.charset.StandardCharsets.UTF_8;

class AdsbDemodulationTest {
    @Test
    void AdsbDemodulationTestWithBigSampleFile() throws IOException {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            int index = 0;
            //d.advance(80960);
            while ((m = d.nextMessage()) != null){
                /*
                String string = "8D4D22289909451F10048C38343B";
                boolean isEqual = true;
                for (int i = 0; i < 28; i++) {
                    if (string.charAt(i) != m.bytes().toString().charAt(i)){
                        isEqual = false;
                    }
                }
                if (isEqual){
                    System.out.println("index of plane : " + index + ", plane : " + m);
                }*/
                /*
                if (index <= 10){
                    System.out.println("index of plane : " + index + ", plane : " + m);
                }*/
                System.out.println("index of plane : " + index + ", plane : " + m);
                index++;
            }
        }
    }
}

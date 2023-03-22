/*
 *	Author:      Samuel Steullet
 *	Date:        22.02.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        22.02.2023
 */

import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AircraftIdentificationMessageTest {
    @Test
    void AircraftIdentificationMessageTestWithRawMessages() throws IOException{
        List<RawMessage> listRawMessages = new ArrayList<>();
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            while ((m = d.nextMessage()) != null){
                if (AircraftIdentificationMessage.of(m) != null){
                    System.out.println(AircraftIdentificationMessage.of(m));
                    System.out.println("-----------------------------------------------------------------");
                }
            }
    } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void AirbornePositionMessage5FirstMessages() throws IOException {
        List<String> expectedListPrintedMessages5 = List.of("AircraftIdentificationMessage[\ntimeStampNs=1499146900,\nicaoAddress=IcaoAddress[string=4D2228],\ncategory=163,\ncallSign=CallSign[string=RYR7JD]]",
                "AircraftIdentificationMessage[\ntimeStampNs=2240535600,\nicaoAddress=IcaoAddress[string=01024C],\ncategory=163,\ncallSign=CallSign[string=MSC3361]]",
                "AircraftIdentificationMessage[\ntimeStampNs=2698727800,\nicaoAddress=IcaoAddress[string=495299],\ncategory=163,\ncallSign=CallSign[string=TAP931]]",
                "AircraftIdentificationMessage[\ntimeStampNs=3215880100,\nicaoAddress=IcaoAddress[string=A4F239],\ncategory=165,\ncallSign=CallSign[string=DAL153]]",
                "AircraftIdentificationMessage[\ntimeStampNs=4103219900,\nicaoAddress=IcaoAddress[string=4B2964],\ncategory=161,\ncallSign=CallSign[string=HBPRO]]");

        List<String> actualList5Messages = new ArrayList<>();

        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            int counter = 0;
            boolean whileTrue = true;
            while (whileTrue) {
                m = d.nextMessage();
                if (AircraftIdentificationMessage.of(m) != null) {
                    actualList5Messages.add(AircraftIdentificationMessage.of(m).toString());
                    counter++;
                    if (counter == 5) {
                        whileTrue = false;
                    }
                }
            }
            for (int i = 0; i < 5; i++) {
                assertEquals(expectedListPrintedMessages5.get(i), actualList5Messages.get(i));
            }
        }
    }
}


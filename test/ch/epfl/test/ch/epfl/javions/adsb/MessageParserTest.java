/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */
package ch.epfl.test.ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */

import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

class MessageParserTest {
    @Test
    void MessageParserTestPrintAllMessages() {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator demodulator = new AdsbDemodulator(s);
            RawMessage actualMessage;
            while ((actualMessage = demodulator.nextMessage()) != null) {
                if (MessageParser.parse(actualMessage) != null){
                    System.out.println(MessageParser.parse(actualMessage));
                    System.out.println("-----------------------------------------------------");
                }
            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

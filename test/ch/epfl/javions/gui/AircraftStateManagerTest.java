/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.adsb.RawMessage;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AircraftStateManagerTest {
    @Test
    void littleTestAircraftStateManager(){
        List<String> listString = List.of(" 13081000: 8D4D24802258A534DF38208E8EED", " 36079000: 8D3C4DC8998CA882E0A409307559", "104283800: 8D40627999907492F858094A0D56");
        try (DataInputStream s = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("resources/messages_20230318_0915.bin")))){
            byte[] bytes = new byte[RawMessage.LENGTH];
            for (String string : listString) {
                long timeStampNs = s.readLong();
                int bytesRead = s.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                ByteString message = new ByteString(bytes);
                System.out.printf("%13d: %s\n", timeStampNs, message);
                assertEquals(string, String.format("%9d", timeStampNs) + ": " +  message);
            }
        } catch (EOFException e) { /* nothing to do */ } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

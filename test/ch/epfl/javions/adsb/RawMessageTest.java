/*
 *	Author:      Samuel Steullet
 *	Date:        15.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        15.03.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.aircraft.IcaoAddress;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

class RawMessageTest {
    @Test
    void RawMessageTestTypeCode() throws FileNotFoundException {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator demodulator = new AdsbDemodulator(s);
            RawMessage message1 = demodulator.nextMessage();
            RawMessage message2 = demodulator.nextMessage();
            RawMessage message3 = demodulator.nextMessage();

            int typeCodeExpected1 = 31;
            int typeCodeExpected2 = 11;
            int typeCodeExpected3 = 19;

            int typeCodeReturned1 = message1.typeCode();
            int typeCodeReturned2 = message2.typeCode();
            int typeCodeReturned3 = message3.typeCode();

            assertEquals(typeCodeExpected1, typeCodeReturned1);
            assertEquals(typeCodeExpected2, typeCodeReturned2);
            assertEquals(typeCodeExpected3, typeCodeReturned3);

            long Message1 = 0xF8210002004BB8L;
            long Message2 = 0x58B302E6E15FA3L;
            long Message3 = 0x990CE72C700890L;

            long typeCodeStaticReturned1 = RawMessage.typeCode(Message1);
            long typeCodeStaticReturned2 = RawMessage.typeCode(Message2);
            long typeCodeStaticReturned3 = RawMessage.typeCode(Message3);

            assertEquals(typeCodeExpected1, typeCodeStaticReturned1);
            assertEquals(typeCodeExpected2, typeCodeStaticReturned2);
            assertEquals(typeCodeExpected3, typeCodeStaticReturned3);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void RawMessageTestPayload() throws FileNotFoundException {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator demodulator = new AdsbDemodulator(s);
            RawMessage message1 = demodulator.nextMessage();
            RawMessage message2 = demodulator.nextMessage();
            RawMessage message3 = demodulator.nextMessage();

            long MessageExpected1 = 0xF8210002004BB8L;
            long MessageExpected2 = 0x58B302E6E15FA3L;
            long MessageExpected3 = 0x990CE72C700890L;

            long MessageReturned1 = message1.payload();
            long MessageReturned2 = message2.payload();
            long MessageReturned3 = message3.payload();

            assertEquals(MessageExpected1, MessageReturned1);
            assertEquals(MessageExpected2, MessageReturned2);
            assertEquals(MessageExpected3, MessageReturned3);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void RawMessageTestIcaoAddress() throws FileNotFoundException {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator demodulator = new AdsbDemodulator(s);
            RawMessage message1 = demodulator.nextMessage();
            RawMessage message2 = demodulator.nextMessage();
            RawMessage message3 = demodulator.nextMessage();

            IcaoAddress addressExpected1 = new IcaoAddress("4B17E5");
            IcaoAddress addressExpected2 = new IcaoAddress("495299");
            IcaoAddress addressExpected3 = new IcaoAddress("39D300");

            IcaoAddress addressReturned1 = message1.icaoAddress();
            IcaoAddress addressReturned2 = message2.icaoAddress();
            IcaoAddress addressReturned3 = message3.icaoAddress();

            assertEquals(addressExpected1, addressReturned1);
            assertEquals(addressExpected2, addressReturned2);
            assertEquals(addressExpected3, addressReturned3);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void RawMessageTestDownLinkFormat(){
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator demodulator = new AdsbDemodulator(s);
            RawMessage message1 = demodulator.nextMessage();
            RawMessage message2 = demodulator.nextMessage();
            RawMessage message3 = demodulator.nextMessage();

            int DFExpected = 17;

            int DFReturned1 = message1.downLinkFormat();
            int DFReturned2 = message2.downLinkFormat();
            int DFReturned3 = message3.downLinkFormat();

            assertEquals(DFExpected, DFReturned1);
            assertEquals(DFExpected, DFReturned2);
            assertEquals(DFExpected, DFReturned3);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    void RawMessageTestOfNegativeTime() throws IOException {
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            byte[] CorrectBytes = {2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
            assertThrows(IllegalArgumentException.class, () -> {new RawMessage(-5, new ByteString(CorrectBytes));});
            byte[] incorrectBytes = {2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 25, 4};
            assertThrows(IllegalArgumentException.class, () -> {new RawMessage(5, new ByteString(incorrectBytes));});
        }
    }
}

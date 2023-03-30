/*
 *	Author:      Samuel Steullet
 *	Date:        22.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        22.03.2023
 */
import ch.epfl.javions.ByteString;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.testng.Assert.assertEquals;

class AirbornePositionMessageTest {
    @Test
    void AirbornePositionMessageAfficherTout() throws IOException {
        List<RawMessage> listRawMessages = new ArrayList<>();
        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            while ((m = d.nextMessage()) != null) {
                if (AirbornePositionMessage.of(m) != null){
                    System.out.println(AirbornePositionMessage.of(m));
                    System.out.println("-----------------------------------------------------------------");
                }
            }
        }
    }
    @Test
    void AirbornePositionMessageTestAltitudeQ0(){
        byte[] byteList1 = {(byte)0X8D, (byte)0X39, (byte)0X20, (byte)0X35, (byte)0X59, (byte)0XB2, (byte)0X25, (byte)0XF0, (byte)0X75, (byte)0X50, (byte)0XAD, (byte)0XBE, (byte)0X32, (byte)0X8F};
        byte[] byteList2 = {(byte)0X8D, (byte)0XAE, (byte)0X02, (byte)0XC8, (byte)0X58, (byte)0X64, (byte)0XA5, (byte)0XF5, (byte)0XDD, (byte)0X49, (byte)0X75, (byte)0XA1, (byte)0XA3, (byte)0XF5};
        RawMessage rawMessage1 = new RawMessage(0, new ByteString(byteList1));
        RawMessage rawMessage2 = new RawMessage(0, new ByteString(byteList2));

        assertEquals(3474.72, AirbornePositionMessage.of(rawMessage1).altitude(), 2);
        assertEquals(7315.20, AirbornePositionMessage.of(rawMessage2).altitude(), 2);
    }
    @Test
    void AirbornePositionMessage5FirstMessages() throws IOException{
        List<String> expectedListPrintedMessages5 = List.of("AirbornePositionMessage[\ntimeStampNs=75898000,\nicaoAddress=IcaoAddress[string=495299],\naltitude=10546.08,\nparity=0,\nx=0.6867904663085938, y=0.7254638671875]",
        "AirbornePositionMessage[\ntimeStampNs=116538700,\nicaoAddress=IcaoAddress[string=4241A9],\naltitude=1303.02,\nparity=0,\nx=0.702667236328125, y=0.7131423950195312]",
        "AirbornePositionMessage[\ntimeStampNs=138560100,\nicaoAddress=IcaoAddress[string=4D2228],\naltitude=10972.800000000001,\nparity=1,\nx=0.6243515014648438, y=0.4921417236328125]",
        "AirbornePositionMessage[\ntimeStampNs=208135700,\nicaoAddress=IcaoAddress[string=4D029F],\naltitude=4244.34,\nparity=0,\nx=0.747222900390625, y=0.7342300415039062]",
        "AirbornePositionMessage[\ntimeStampNs=233069800,\nicaoAddress=IcaoAddress[string=3C6481],\naltitude=10370.82,\nparity=0,\nx=0.8674850463867188, y=0.7413406372070312]");

        List<String> actualList5Messages = new ArrayList<>();

        String f = "resources/samples_20230304_1442.bin";
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            int counter = 0;
            boolean whileTrue = true;
            while (whileTrue) {
                m = d.nextMessage();
                if (AirbornePositionMessage.of(m) != null){
                    actualList5Messages.add(AirbornePositionMessage.of(m).toString());
                    counter++;
                    if (counter == 5){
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

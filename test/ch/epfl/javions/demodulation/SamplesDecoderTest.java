/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

class SamplesDecoderTest {
    @Test
    void SamplesDecoderTestWithFile() throws FileNotFoundException {
        //var sampleURL = getClass().getResource("/samples.bin");
        try (InputStream stream = new FileInputStream("resources/samples.bin")){
            SamplesDecoder decode = new SamplesDecoder(stream, 100);
            short[] batch = new short[100];
            decode.readBatch(batch);
            short[] expected = {-3, 8, -9, -8, -5, -8, -12, -16, -23, -9};
            for (int i = 0 ; i < expected.length ; i++){
                //assertEquals(expected[i], batch[i]);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

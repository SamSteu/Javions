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
        try (InputStream stream = new FileInputStream("samples.bin")){
            SamplesDecoder decode = new SamplesDecoder(stream, 10);
            short[] batch = new short[10];
            decode.readBatch(batch);
            short[] expected = {-3, 8, -9, -8, -5, -8, -12, -16, -23, -9};
            assertEquals(expected, batch);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

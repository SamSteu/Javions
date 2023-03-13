/*
 *	Author:      Samuel Steullet
 *	Date:        07.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        07.03.2023
 */

import ch.epfl.javions.demodulation.PowerComputer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

class PowerComputerTest {
    @Test
    void PowerComputerTestWithSampleBin() throws IOException {
        try (InputStream stream = new FileInputStream("resources/samples.bin")) {
            PowerComputer powerComp = new PowerComputer(stream, 64);
            int[] batch = new int[64];
            powerComp.readBatch(batch);
            int[] expectedBatch = {73, 292, 65, 745, 98, 4226, 12244, 25722};
            for (int i = 0; i < 8; i++) {
                assertEquals(expectedBatch[i], batch[i]);
            }
        }
    }

    @Test
    void PowerComputerTest2Read() throws IOException {
        try (InputStream stream = new FileInputStream("resources/samples.bin")) {
            PowerComputer powerComp = new PowerComputer(stream, 64);
            int[] batch1 = new int[64];
            powerComp.readBatch(batch1);
            powerComp.readBatch(batch1);
            int i = 0;
        }
    }
}

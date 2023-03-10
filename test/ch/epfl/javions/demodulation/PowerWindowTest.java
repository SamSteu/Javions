/*
 *	Author:      Samuel Steullet
 *	Date:        09.03
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        09.03.2023
 */

import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class PowerWindowTest {
    @Test
    void PowerWindowTestAdvanceAndGet() throws FileNotFoundException {
        try (InputStream stream = new FileInputStream("resources/samples.bin")) {
            PowerWindow window = new PowerWindow(stream, 16);
            window.advanceBy(10);
            assertEquals(window.get(5), 521);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
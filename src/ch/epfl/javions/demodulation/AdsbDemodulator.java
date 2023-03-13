/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */

import ch.epfl.javions.adsb.RawMessage;

import java.io.IOException;
import java.io.InputStream;

public final class AdsbDemodulator {
    private PowerWindow window;
    public AdsbDemodulator(InputStream samplesStream) throws IOException {
        window = new PowerWindow(samplesStream, 1200)  ;
    }
    /*
    public RawMessage nextMessage() throws IOException{
        window.advance();
    }*/
}

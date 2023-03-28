/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */
package ch.epfl.javions.adsb;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.03.2023
 */

import ch.epfl.javions.aircraft.IcaoAddress;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

class AircraftStateAccumulatorTest {
    @Test
    void AircraftStateAccumulatorTestPrintAll() throws IOException {
        String f = "resources/samples_20230304_1442.bin";
        String finalString = "altitude : 10972.800000000001\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.620176717638969°, 45.71530147455633°)\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.621292097494006°, 45.715926848351955°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "catégorie : 163\n" +
                "indicatif : CallSign[string=RYR7JD]\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.62225341796875°, 45.71644593961537°)\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.623420681804419°, 45.71704415604472°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.624397089704871°, 45.71759032085538°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.625617997720838°, 45.71820789948106°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.626741759479046°, 45.718826316297054°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.627952609211206°, 45.71946484968066°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.629119873046875°, 45.72007002308965°)\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.630081193521619°, 45.7205820735544°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.631163045763969°, 45.72120669297874°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "catégorie : 163\n" +
                "indicatif : CallSign[string=RYR7JD]\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.633909627795219°, 45.722671514377°)\n" +
                "vitesse : 209.59113184813597\n" +
                "direction : 0.9194406912631904\n" +
                "altitude : 10972.800000000001\n" +
                "position : (5.634819064289331°, 45.72314249351621°)";
        IcaoAddress expectedAddress = new IcaoAddress("4D2228");
        try (InputStream s = new FileInputStream(f)) {
            AdsbDemodulator d = new AdsbDemodulator(s);
            RawMessage m;
            AircraftState state = new AircraftState();
            AircraftStateAccumulator a = new AircraftStateAccumulator(state);
            while ((m = d.nextMessage()) != null) {
                if (!m.icaoAddress().equals(expectedAddress)) continue;

                Message pm = MessageParser.parse(m);
                if (pm != null) a.update(pm);
            }
            assertEquals(finalString, state.getAddition());
        }
    }
}

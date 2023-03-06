/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */

import java.io.IOException;
import java.io.InputStream;

public final class PowerWindow {
    private PowerComputer power;
    private int size;
    public PowerWindow(InputStream stream, int windowSize) throws IOException {
        if ((windowSize < 0) || (windowSize >= Math.scalb(1, 16))){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        power = new PowerComputer(stream, windowSize);
        size = windowSize;
    }
    /*
    public int size(){return size;}

    public long position(){}

    public boolean isFull(){}

    public int get(int i){}

    public void advance() throws IOException{}

    public void advanceBy(int offset) throws IOException {}*/
}

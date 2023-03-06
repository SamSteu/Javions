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

public final class PowerComputer {
    private SamplesDecoder decoder;
    public PowerComputer(InputStream stream, int batchsize){
        if ((batchsize % 8 != 0) || (batchsize <= 0)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        decoder = new SamplesDecoder(stream, batchsize);
    }
    public int readBatch(int[] batch) throws IOException{
        return -3;
    }
}

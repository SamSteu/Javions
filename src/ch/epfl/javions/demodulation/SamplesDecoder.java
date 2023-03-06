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
import java.util.Objects;

public final class SamplesDecoder {
    private byte[] octetList;
    private InputStream stream;
    public SamplesDecoder(InputStream stream, int batchsize){
        Objects.requireNonNull(stream);
        if (batchsize <= 0){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        octetList = new byte[batchsize * 2];
        this.stream = stream;
    }
    public int readBatch(short[] batch) throws IOException {
        stream.readNBytes(octetList.length);
    }
}

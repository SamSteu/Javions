/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */

import ch.epfl.javions.Bits;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public final class SamplesDecoder {
    private byte[] octetList;
    private InputStream stream;
    private int size;
    public SamplesDecoder(InputStream stream, int batchsize){
        Objects.requireNonNull(stream);
        if (batchsize <= 0){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        octetList = new byte[batchsize * 2];
        this.stream = stream;
        size = batchsize;
    }
    public int readBatch(short[] batch) throws IOException {
        if (batch.length != size){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        byte[] byteRead = stream.readNBytes(size);
        for (int i = 0 ; i < byteRead.length ; i++){
            batch[i / 2] = (short)((Bits.extractUInt(byteRead[i + 1], 3, 4) << 8) + byteRead[i]);
        }
        return size;
    }
}

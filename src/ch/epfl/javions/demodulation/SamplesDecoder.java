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

    /**
     * @param batch is the list of shorts in which the changes will be occuring
     * @return the number of bytes read
     * @throws IOException
     */
    public int readBatch(short[] batch) throws IOException {
        if (batch.length != size / 2){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        byte[] byteRead = new byte[size];
        int numberByteRead = stream.readNBytes(byteRead, 0, size);
        for (int i = 0 ; i < byteRead.length - 1 ; i++){
            batch[i / 2] = (short)((((byteRead[i + 1] & 0xF) << 8) | byteRead[i]) % Math.scalb(1, 11));
            i++;
        }
        if (numberByteRead == size){
            return numberByteRead;
        }
        else return Math.floorDiv(size, 2);
    }
}

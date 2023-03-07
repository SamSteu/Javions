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
        if (batch.length != size){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }

        int numberByteRead = stream.readNBytes(octetList, 0, size * 2);
        for (int i = 0 ; i < octetList.length ; i++){       //-1??
            batch[i / 2] = (short)((((octetList[i + 1] & 0xF) << 8) | octetList[i]) % Math.scalb(1, 11));
            i++;
        }
        if (numberByteRead == size){
            return numberByteRead;
        }
        else return Math.floorDiv(size, 2);
    }
}

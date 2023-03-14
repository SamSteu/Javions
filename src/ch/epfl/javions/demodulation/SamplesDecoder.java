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

    /**
     * @param stream of octets to read
     * @param batchsize : number of decoded shorts you want to have
     */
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
     * @throws IOException in case of illegal InputStream
     * @throws IllegalArgumentException if the length of the batch is not equal to batchsize put in
     * the constructor argument
     */
    public int readBatch(short[] batch) throws IOException {
        if (batch.length != size){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }

        //store the number of bytes that have been read in numberByteRead
        //The store the bytes needed in octetList :
        int numberByteRead = stream.readNBytes(octetList, 0, size * 2);
        //browse the octetList to produce the batch elements :
        for (int i = 0 ; i < octetList.length ; i++){       //-1??
            batch[i / 2] = (short)((((octetList[i + 1] & 0xFF) << 8) | octetList[i] & 0xFF) - Math.scalb(1, 11));
            i++;
        }
        //return the number of decoded short produced if the end of the flow hasn't been reached :
        if (numberByteRead == size * 2){
            return size;
        }
        //else return the number of bytes that was needed to be read divided by 2 :
        else return Math.floorDiv(numberByteRead, 2);
    }
}

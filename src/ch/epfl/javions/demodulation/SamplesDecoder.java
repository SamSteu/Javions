/*
 *	Author:      Samuel Steullet
 *	Date:        06.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        06.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Bits;
import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * class used to convert octets that come from the radio to signed batch of size 12
 */
public final class SamplesDecoder {
    private byte[] octetList;
    private final InputStream stream;
    private final int size;
    private final static int SIZE_MULTIPLICATIVE = 2;
    private final static int SUBSTRACTOR_BIAS = (int)Math.scalb(1, 11);

    /**
     * @param stream of octets to read
     * @param batchsize : number of decoded shorts you want to have
     * @throws NullPointerException if the stream is null
     * @throws IllegalArgumentException if the batchsize is smaller or equal to 0
     */
    public SamplesDecoder(InputStream stream, int batchsize){
        Objects.requireNonNull(stream);
        Preconditions.checkArgument(!(batchsize <= 0));
        octetList = new byte[batchsize * SIZE_MULTIPLICATIVE];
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
        Preconditions.checkArgument(!(batch.length != size));

        //store the number of bytes that have been read in numberByteRead
        //The store the bytes needed in octetList :
        int numberByteRead = stream.readNBytes(octetList, 0, size * SIZE_MULTIPLICATIVE);
        //browse the octetList to produce the batch elements :
        for (int i = 0 ; i < numberByteRead ; i++){
            batch[i / 2] = (short)((((octetList[i + 1] & 0xFF) << Byte.SIZE) | octetList[i] & 0xFF) - SUBSTRACTOR_BIAS);
            i++;
        }
        //return the number of decoded short produced if the end of the flow hasn't been reached :
        if (numberByteRead == size * SIZE_MULTIPLICATIVE){
            return size;
        }
        //else return the number of bytes that was needed to be read divided by 2 :
        else return Math.floorDiv(numberByteRead, SIZE_MULTIPLICATIVE);
    }
}

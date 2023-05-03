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

import ch.epfl.javions.Preconditions;

import java.io.IOException;
import java.io.InputStream;

/**
 * class used to calculate the power batch from a sampleDecoder
 */
public final class PowerComputer {
    private final SamplesDecoder decoder;
    private short[] powerOctetList;
    private int lastIndex = 0;                    //LastIndex will indicate the index according to powerOctetList of the first element of the 8 length list
    private short[] eightLastBatch = new short[8];
    private final static int BATCHSIZE_DIVIDER = 8;

    /**
     *
     * @param stream of octet to read
     * @param batchsize : number of powered elements you want to have
     * @throws IOException in case of illegal InputStream
     * @throws IllegalArgumentException if the batchsize is not a multiple of 8 or if the batchsize is negative
     */
    public PowerComputer(InputStream stream, int batchsize) throws IOException {
        Preconditions.checkArgument(!((batchsize % BATCHSIZE_DIVIDER != 0) || (batchsize <= 0)));
        powerOctetList = new short[batchsize * 2];      //creates a list of size 2 times the batchsize to store the decoded octets
        decoder = new SamplesDecoder(stream, batchsize * 2);

    }


    /**
     *
     * @param batch modified with the power formula
     * @return the number of elements placed in batch
     * @throws IOException in case of illegal input/output
     * @throws IllegalArgumentException if the batch list is not equal to the batchsize put in constructor argument
     */
    public int readBatch(int[] batch) throws IOException{
        Preconditions.checkArgument(!(batch.length != powerOctetList.length / 2));
        int numberSampleRead = decoder.readBatch(powerOctetList);
        int actualIndex = 0;

        for (int i = 0 ; i < numberSampleRead ; i += 2){
            actualIndex = i % 8;
            eightLastBatch[actualIndex] = powerOctetList[i];
            actualIndex = (actualIndex + 1) % 8;
            eightLastBatch[actualIndex] = powerOctetList[i + 1];

            batch[i / 2] = ((eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6]) * (eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6])) +
                    ((eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7]) * (eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7]));
        }
        return numberSampleRead / 2;
    }
}

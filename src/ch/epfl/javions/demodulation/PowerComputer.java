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
    private short[] powerOctetList;
    private int lastIndex = 0;
    private short[] eightLastBatch = new short[8];
    public PowerComputer(InputStream stream, int batchsize) throws IOException {
        if ((batchsize % 8 != 0) || (batchsize <= 0)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        powerOctetList = new short[batchsize];
        decoder = new SamplesDecoder(stream, batchsize);
        decoder.readBatch(powerOctetList);

    }

    /**
     *
     * @param batch
     * @return
     * @throws IOException
     */
    public int readBatch(int[] batch) throws IOException{
        //First 4 parts :
        int indexEight = 0;
        int batchIndex = 0;
        int numberOfBatchPlaced = 0;
        for (int i = 0; i < 4; i++) {
            eightLastBatch[indexEight] = powerOctetList[indexEight];
            eightLastBatch[indexEight + 1] = powerOctetList[indexEight + 1];
            batch[batchIndex] = (int)(Math.pow(eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6], 2) +
                    Math.pow(eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7], 2));
            numberOfBatchPlaced++;
            indexEight += 2;
            batchIndex++;
        }
        lastIndex = 2;
        int actualBatchIndex = 4;
        //Until the end :
        for (int i = 0; i < (powerOctetList.length / 2 - 4); i++) {
            int add = 0;
            for (int j = lastIndex; j < lastIndex + 8; j++) {
                eightLastBatch[add] = powerOctetList[j];
                add++;
            }
            batch[actualBatchIndex] = (int)(Math.pow(eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6], 2) + Math.pow(eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7], 2));
            numberOfBatchPlaced++;
            actualBatchIndex++;
            lastIndex += 2;
        }
        return numberOfBatchPlaced;
    }
}

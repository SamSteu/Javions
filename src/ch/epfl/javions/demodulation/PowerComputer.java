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

public final class PowerComputer {
    private SamplesDecoder decoder;
    private short[] powerOctetList;
    private int lastIndex = 0;                    //LastIndex will indicate the index according to powerOctetList of the first element of the 8 length list
    private short[] eightLastBatch = new short[8];
    private boolean readBatchOnce = false;
    private int decoderBatchRead = 0;

    /**
     *
     * @param stream of octet to read
     * @param batchsize : number of powered elements you want to have
     * @throws IOException in case of illegal InputStream
     * @throws IllegalArgumentException if the batchsize is not a multiple of 8 or if the batchsize is negative
     */
    public PowerComputer(InputStream stream, int batchsize) throws IOException {
        Preconditions.checkArgument(!((batchsize % 8 != 0) || (batchsize <= 0)));
        powerOctetList = new short[batchsize * 2];      //creates a list of size 2 times the batchsize to store the decoded octets
        decoder = new SamplesDecoder(stream, batchsize * 2);
        decoderBatchRead = decoder.readBatch(powerOctetList);      //store the decoded octets in powerOctetList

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
        //First 4 batch elements :
        if (!readBatchOnce){
            readBatchOnce = true;
        }
        else decoderBatchRead = decoder.readBatch(powerOctetList);
        int indexEight = 0;                 //index of new element in the 8 length list
        int batchIndex = 0;                 //index of new powered element in the parameter batch
        int numberOfBatchPlaced = 0;        //number to return
        for (int i = 0; i < 4; i++) {
            //Place the first 2 elements  :
            eightLastBatch[indexEight] = powerOctetList[indexEight];
            eightLastBatch[indexEight + 1] = powerOctetList[indexEight + 1];
            //do the power calculation :
            batch[batchIndex] = (int)(((eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6]) * (eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6])) +
                    ((eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7]) * (eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7])));
            numberOfBatchPlaced++;
            indexEight += 2;        //we add 2 because we put 2 elements in the 8 length list and we don't want override
            batchIndex++;
        }

        //Until the end :
        lastIndex = 2;          //LastIndex will indicate the index according to powerOctetList of the first element of the 8 length list  :
        int actualBatchIndex = 4;       //index in the batch to place new element
        for (int i = 0; i < (batch.length - 4); i++) {
            //Fill the 8 length list but 2 elements right :
            int add = 0;        //index of the 8 length list
            for (int j = lastIndex; j < lastIndex + 8; j++) {
                eightLastBatch[add] = powerOctetList[j];
                add++;
            }
            //calculation for the new batch element :
            batch[actualBatchIndex] = (int)(((eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6]) * (eightLastBatch[0] - eightLastBatch[2] + eightLastBatch[4] - eightLastBatch[6])) +
                    ((eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7]) * (eightLastBatch[1] - eightLastBatch[3] + eightLastBatch[5] - eightLastBatch[7])));
            numberOfBatchPlaced++;
            actualBatchIndex++;
            lastIndex += 2;     //we want to shift the 8 length list 2 elements to the right
        }
        return decoderBatchRead / 2;
    }
}

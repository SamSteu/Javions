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

import javax.naming.ldap.PagedResultsControl;
import java.io.IOException;
import java.io.InputStream;

/**
 * class used to represent a fixed size window placed on the power batch given by PowerComputer
 */
public final class PowerWindow {
    private final PowerComputer power;
    private final int size;
    private int startIndex;                         //index of first element of the windowList
    private long position;                          //number of times advance() has been called (reset when the 2 lists swaps)
    private boolean notAtTheEndOfStream = true;     //tells if the window is full
    private int[] pairList;
    private int[] oddList;
    private boolean pairListIsActualList = true;
    private int lastIndex = -1;
    private boolean streamNotNull = true;
    private final static int SIZE_OF_LIST = (int)Math.scalb(1, 16);

    /**
     * @param stream of octets to read
     * @param windowSize
     * @throws IOException in case of illegal input
     * @throws IllegalArgumentException if windowSize is negative or if it is bigger than 2^16
     */
    public PowerWindow(InputStream stream, int windowSize) throws IOException {
        Preconditions.checkArgument(!((windowSize <= 0) || (windowSize > Math.scalb(1, 16))));
        pairList = new int[(int)(SIZE_OF_LIST)];
        oddList = new int[(int)(SIZE_OF_LIST)];
        power = new PowerComputer(stream, (int)SIZE_OF_LIST);
        int isNull = power.readBatch(pairList);          //we fill pairList
        if (isNull == 0){
            streamNotNull = false;
        }
        size = windowSize;
        position = 0;
    }

    /**
     * @return the size of the window
     */
    public int size(){return size;}

    /**
     * @return the number of time advance() has been called
     */
    public long position(){return position;}

    /**
     * @return false if we reached the end of the stream
     */
    public boolean isFull(){return notAtTheEndOfStream && streamNotNull;}

    /**
     * @param i : index of the element to have
     * @return the power element at index i
     * @throws IndexOutOfBoundsException if the index is negative of if the index is bigger than the size
     * of the window
     */
    public int get(int i){
        if ((i < 0) || (i >= size)){
            throw new IndexOutOfBoundsException();
        }
        //if the window is on one list :
        if (!(startIndex + i >= pairList.length)){
            if (pairListIsActualList){
                return pairList[startIndex + i];
            }
            else return oddList[startIndex + i];
        }
        //If we are between 2 lists :
        else{
            if (pairListIsActualList){
                return oddList[i - pairList.length + startIndex];
            }
            else return pairList[i - pairList.length + startIndex];
        }
    }

    /**
     * shift the window on element
     * @throws IOException
     */
    public void advance() throws IOException{
        position++;
        startIndex++;
        if (lastIndex != -1){
            if (lastIndex == 0){
                notAtTheEndOfStream = false;
            }
            lastIndex--;
        }


        //checks if we change list :
        if (startIndex == pairList.length - size){
            if (pairListIsActualList){
                int numElementsPlacedInPairBatch = power.readBatch(oddList);
                //checks if pairList is full :
                if (numElementsPlacedInPairBatch != pairList.length){
                    lastIndex = numElementsPlacedInPairBatch;
                }
                else notAtTheEndOfStream = true;
            }
            else{
                int numElementsPlacedInOddBatch = power.readBatch(pairList);
                //checks if pairList is full :
                if (numElementsPlacedInOddBatch != pairList.length){
                    lastIndex = numElementsPlacedInOddBatch;
                }
                else notAtTheEndOfStream = true;
            }
        }
        if (startIndex >= pairList.length){
            startIndex = 0;
            if (pairListIsActualList){
                pairListIsActualList = false;
            }
            else pairListIsActualList = true;
        }


    }

    /**
     * shift the window by the number of offset
     * @param offset
     * @throws IOException
     * @throws IllegalArgumentException is the offset is negative
     */
    public void advanceBy(int offset) throws IOException {
        Preconditions.checkArgument(!(offset < 0));
        //use advance "offset" times :
        for (int i = 0; i < offset; i++) {
            advance();
        }
    }
    public boolean isNull(){return !streamNotNull;}
}

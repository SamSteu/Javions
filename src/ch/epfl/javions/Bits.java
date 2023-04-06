/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        24.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

public class Bits {
    private Bits(){}
    /**
     * @param value from which we want to extract
     * @param start index
     * @param size of the extraction
     * @return the extracted bits from start to start + size
     */
    public static int extractUInt(long value, int start, int size){
        Preconditions.checkArgument(!((size <= 0) || (size >= Integer.SIZE)));
        if ((start + size > Long.SIZE) || (start < 0)){
            IndexOutOfBoundsException e = new IndexOutOfBoundsException();
            throw e;
        }
        else{
            long l = value >>> start;
            int mask = (int)(Math.scalb(1, size) - 1);
            return (int)l & mask;
        }
    }

    /**
     *
     * @param value (long)
     * @param index of the bit we want to test
     * @return true if the bit at the index is 1
     */
    public static boolean testBit(long value, int index){
        if ((index < 0) || (index > 63)){
            IndexOutOfBoundsException e = new IndexOutOfBoundsException();
            throw e;
        }
        else{
            long l = value >>> index;
            int mask = 1;
            return (l & mask) == 1;
        }
    }
}

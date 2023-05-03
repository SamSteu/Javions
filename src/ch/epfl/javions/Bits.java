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

import java.util.Objects;

public class Bits {
    private Bits(){}
    /**
     * @param value from which we want to extract
     * @param start index
     * @param size of the extraction
     * @return the extracted bits from start to start + size
     * @throws IllegalArgumentException if the size is smaller or equals to 0 or if the size
     * is bigger or equal than the max size of integer
     * @throws IndexOutOfBoundsException if start is smaller than 0 or if start + size is bigger than
     * the size of long value
     */
    public static int extractUInt(long value, int start, int size){
        Preconditions.checkArgument(!((size <= 0) || (size >= Integer.SIZE)));
        Objects.checkFromIndexSize(start, size, Long.SIZE);
        long l = value >>> start;
        int mask = (int)(Math.scalb(1, size) - 1);
        return (int)l & mask;
    }

    /**
     *
     * @param value (long)
     * @param index of the bit we want to test
     * @return true if the bit at the index is 1
     * @throws IndexOutOfBoundsException if the index is smaller than 0 or if the index is bigger
     * or equal than the max size of long value
     */
    public static boolean testBit(long value, int index){
        Objects.checkIndex(index, Long.SIZE);
        long l = value >>> index;
        int mask = 1;
        return (l & mask) == 1;
    }
}

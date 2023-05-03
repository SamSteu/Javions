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

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

public final class ByteString {
    private final byte[] byteList;

    /**
     * clones the bytes into the ByteString
     * @param bytes that forms the byteString
     */
    public ByteString(byte[] bytes){
        byteList = bytes.clone();
    }

    /**
     * @param HexString : hexadecimal that you want to convert
     * @return the convertion of the HexString into octet
     */
    public static ByteString ofHexadecimalString(String HexString){
        return new ByteString(HexFormat.of().withUpperCase().parseHex(HexString));
    }

    /**
     * @return the number of octets dans the byteList contains
     */
    public int size(){
        return byteList.length;
    }

    /**
     * @param index of octet
     * @return the octet at the index in the byteList
     * @throws ArrayIndexOutOfBoundsException if the index is out of bound
     */
    public int byteAt(int index){
        return Byte.toUnsignedInt(byteList[index]);
    }

    /**
     * @param fromIndex : index of the first octet (included)
     * @param toIndex : index of the last octet (not included)
     * @return the concat of the octets from "fromIndex" to "toIndex" not included into a long
     * the toIndex octet will be in the weak point of the long
     * @throws IndexOutOfBoundsException if fromIndex is smaller than 0 or if
     * toIndex is bigger than the length of byteList
     * @throws IllegalArgumentException if toIndex - fromIndex is bigger than 8 (Long.BYTES)
     */
    public long bytesInRange(int fromIndex, int toIndex){
        Objects.checkFromToIndex(fromIndex, toIndex, byteList.length);
        Preconditions.checkArgument(!((toIndex - fromIndex) > (Long.BYTES)));
        int compteur = toIndex - fromIndex - 1;
        long retour = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            long inter = byteAt(i);
            inter = inter << compteur * Byte.SIZE;
            retour += inter;
            compteur--;
        }
        return retour;
    }

    /**
     * @param obj0 : object to test equallity
     * @return true if the instance of this object is ByteString
     */
    @Override
    public boolean equals(Object obj0){
        return (obj0 instanceof ByteString) && Arrays.equals(((ByteString) obj0).byteList, byteList);
    }
    public int hashCode(){
        return Arrays.hashCode(byteList);
    }
    @Override
    public String toString(){
        return HexFormat.of().formatHex(byteList).toUpperCase();
    }
}

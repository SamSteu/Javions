/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        24.02.2023
 */

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

public final class ByteString {
    private final byte[] byteList;
    public ByteString(byte[] bytes){
        byteList = bytes.clone();
        //Retourne une chaine d'octets?------------------------
    }

    /**
     * @param HexString : hexadecimal that you want to convert
     * @return the convertion of the HexString into octet
     */
    public static ByteString ofHexadecimalString(String HexString){
        //Test si les exceptions fonctionnent ----------------------------
        HexFormat hexStringFormat = HexFormat.of().withUpperCase();
        return new ByteString(hexStringFormat.parseHex(HexString));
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
     */
    public int byteAt(int index){
        if ((index < 0) || (index >= byteList.length)){
            IndexOutOfBoundsException e = new IndexOutOfBoundsException();
            throw e;
        }
        return Byte.toUnsignedInt(byteList[index]);
    }

    /**
     * @param fromIndex : index of the first octet (included)
     * @param toIndex : index of the last octet (not included)
     * @return the concat of the octets from "fromIndex" to "toIndex" not included into a long
     * the toIndex octet will be in the weak point of the long
     */
    public long bytesInRange(int fromIndex, int toIndex){
        Objects.checkFromToIndex(fromIndex, toIndex, byteList.length);
        /*
        if (((fromIndex < 0) || (fromIndex > byteList.length)) || ((toIndex < 0) || (toIndex > byteList.length))){
            IndexOutOfBoundsException e = new IndexOutOfBoundsException();
            throw e;
        }*/
        if ((toIndex - fromIndex) > (Long.SIZE / 8)){
            IllegalArgumentException e = new IllegalArgumentException();
            throw e;
        }
        int compteur = toIndex - fromIndex - 1; //-1?
        long retour = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            long inter = Byte.toUnsignedLong(byteList[i]);
            inter = inter << compteur * 8;
            retour += inter;
            compteur--;
        }
        return retour;
    }
    //Utiliser equals de Array au lieu?--------------------
    public boolean equals(Object obj0){
        if (obj0 instanceof ByteString obj){
            if (size() == obj.size()){
                for (int i = 0; i < size(); i++) {
                    if (byteAt(i) != obj.byteAt(i)){
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }
    public int hashCode(){
        return Arrays.hashCode(byteList);
    }
    public String toString(){
        StringBuilder sb = new StringBuilder();
        for (byte b : byteList) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}

/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */

import java.util.Collections;

public final class Crc24 {
    public static int GENERATOR = ByteString.ofHexadecimalString("FFF409").byteAt(0);
    public final static int N = 24;
    public Crc24(int generator){

    }
    private static int crc_bitwise(int generator, byte[] octets){
        int[] table = {0, Bits.extractUInt(generator, 23, 24)};
        int crc = 0;
        int[] tabRetour = new int[octets.length * 8];
        //Put all bits into a big list :
        int compteur = 0;
        for (byte octet : octets) {
            for (int i = 7; i >= 0; i--) {
                tabRetour[compteur] = Bits.extractUInt(octet, i, 1);
                compteur++;
            }
        }
        //crc algorithm :
        for (int i = tabRetour.length - 1; i > 0; i--) {
            crc = ((crc << 1) | tabRetour[i] ^ table[Bits.extractUInt(crc, N - 1, 1)]);
        }
        return crc;
    }
    public int crc(byte[] bytes){
        int[] table = new int[bytes.length];
        //Construction of the table :
        int compteur = 0;
        for (byte octet : bytes){
            byte[] singletonOctet = {octet};
            table[compteur] = crc_bitwise(GENERATOR, singletonOctet);
            compteur++;
        }
        int crc = 0;
        for (int octet : table){
            crc = ((crc << 8) | octet) ^ table[Bits.extractUInt(octet, N - 1, N - 8)];
        }
        return Bits.extractUInt(crc, N - 1, N);

    }
    /*
    private static byte[] buildTable(){

    }*/
}

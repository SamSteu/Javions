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
    public static int GENERATOR = (int)ByteString.ofHexadecimalString("FFF409").bytesInRange(0, 3);
    private int generator;
    public final static int N = 24;
    public Crc24(int generator){
        this.generator = generator;
    }
    private static int crc_bitwise(int generator, byte[] octets){
        int[] table = {0, GENERATOR};
        //crc algo on non-0 :
        int crc = 0;
        for (byte octet : octets){
            System.out.println(crc);
            for (int i = 7; i >= 0 ; i--) {
                crc = (((crc << 1) | Bits.extractUInt(octet, i, 1)) ^ table[Bits.extractUInt(crc, N - 1, 1)]);
            }
        }
        //crc algo on 0 :
        for (int i = 0; i < 24; i++) {
            System.out.println(crc);
            crc = (crc << 1) ^ table[Bits.extractUInt(crc, N - 1, 1)];
        }
        return Bits.extractUInt(crc, 0, N);
    }
    public int crc(byte[] bytes){
        return crc_bitwise(generator, bytes);
        /*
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
        return Bits.extractUInt(crc, N - 1, N);*/

    }
    /*
    private static byte[] buildTable(){

    }*/
}

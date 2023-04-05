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
    public final static int GENERATOR = (int)ByteString.ofHexadecimalString("FFF409").bytesInRange(0, 3);
    private int generator;
    private static byte[] bigTable = new byte[256];
    public final static int N = 24;
    public Crc24(int generator){
        this.generator = generator;
        bigTable = buildTable(generator).clone();
    }

    /**
     * @param generator used to check crc
     * @param octets to apply crc
     * @return the crc of the octets using the generator
     */
    private static int crc_bitwise(int generator, byte[] octets){
        int[] table = {0, generator};
        //crc algo on non-0 :
        int crc = 0;
        for (byte octet : octets){
            for (int i = 7; i >= 0 ; i--) {
                crc = (((crc << 1) | Bits.extractUInt(octet, i, 1)) ^ table[Bits.extractUInt(crc, N - 1, 1)]);
            }
        }
        //crc algo on 0 :
        for (int i = 0; i < 24; i++) {
            crc = (crc << 1) ^ table[Bits.extractUInt(crc, N - 1, 1)];
        }
        return Bits.extractUInt(crc, 0, N);
    }
    public int crc(byte[] bytes){
        return crc_bitwise(generator, bytes);
    }

    private static byte[] buildTable(int generator){
        byte [] table = new byte[256];
        //we fill the table with numbers from 0-255 :
        for (int i = 0; i < 256; i++) {
            byte[] arbitraryByteList = {(byte)i};
            table[i] = (byte)crc_bitwise(generator, arbitraryByteList);
            //System.out.println("i = " + i + " : " + table[i]);
        }
        return table;
    }
}

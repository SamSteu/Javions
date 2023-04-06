/*
 *	Author:      Samuel Steullet
 *	Date:        26.02.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        26.02.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Crc24 {
    public final static int GENERATOR = (int)ByteString.ofHexadecimalString("FFF409").bytesInRange(0, 3);
    private int generator;
    private static int[] BIG_TABLE = new int[256];
    public final static int N = 24;

    /**
     * builds the table used for optimized crc algorithm
     * @param generator used for crc calculations
     */
    public Crc24(int generator){
        this.generator = generator;
        BIG_TABLE = buildTable(generator).clone();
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

    /**
     * @param generator used in the crc calculations
     * @param octets : list of octets representing the message
     * @return the crc of the message
     */
    private static int crc_octet(int generator, byte[] octets){
        long crc = 0;
        for (int i = 0; i < octets.length; i++) {
            crc = ((crc << 8) | Byte.toUnsignedInt(octets[i])) ^ BIG_TABLE[Bits.extractUInt(crc, N - 8, 8)];
        }
        for (int i = 0; i < 3; i++) {
            crc = (crc << 8) ^ BIG_TABLE[Bits.extractUInt(crc, N - 8, 8)];
        }
        return Bits.extractUInt(crc, 0, N);
    }

    /**
     * use the optimized octet by octet algorithm
     * @param bytes : list of bytes that composes the message
     * @return the crc of the message
     */
    public int crc(byte[] bytes){
        return crc_octet(generator, bytes);
    }

    /**
     * @param generator used to calulate the crc
     * @return the table used in the crc algorithm
     */
    private static int[] buildTable(int generator){
        int[] table = new int[256];
        //we fill the table with numbers from 0-255 :
        for (int i = 0; i < 256; i++) {
            byte[] arbitraryByteList = {(byte)i};
            table[i] = crc_bitwise(generator, arbitraryByteList);
            //System.out.println("i = " + i + " : " + table[i]);
        }
        return table;
    }
}

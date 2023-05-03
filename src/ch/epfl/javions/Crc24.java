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

import java.util.*;

public final class Crc24 {
    public final static int GENERATOR = 0xff_f4_09;                     //crc24 generator that we use
    private int generator;
    private int numberElementsInTable = 256;
    private int[] bigTable;
    private final static int N = 24;

    /**
     * builds the table used for optimized crc algorithm
     * @param generator used for crc calculations
     */
    public Crc24(int generator){
        this.generator = generator;
        bigTable = new int[numberElementsInTable];
        buildTable(generator);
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
        for (int i = 0; i < N; i++) {
            crc = (crc << 1) ^ table[Bits.extractUInt(crc, N - 1, 1)];
        }
        return Bits.extractUInt(crc, 0, N);


    }

    /**
     * @param generator used in the crc calculations
     * @param octets : list of octets representing the message
     * @return the crc of the message
     */
    private int crc_octet(int generator, byte[] octets){
        buildTable(generator);
        long crc = 0;
        for (int i = 0; i < octets.length; i++) {
            crc = ((crc << Byte.SIZE) | Byte.toUnsignedInt(octets[i])) ^ bigTable[Bits.extractUInt(crc, N - Byte.SIZE, Byte.SIZE)];
        }
        for (int i = 0; i < 3; i++) {
            crc = (crc << Byte.SIZE) ^ bigTable[Bits.extractUInt(crc, N - Byte.SIZE, Byte.SIZE)];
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
    private void buildTable(int generator){
        byte[] arbitrairySingleton = new byte[1];
        //we fill the table with numbers from 0-255 :
        for (int i = 0; i < numberElementsInTable; i++) {
            arbitrairySingleton[0] = (byte) i;
            bigTable[i] = crc_bitwise(generator, arbitrairySingleton);
        }
    }
}

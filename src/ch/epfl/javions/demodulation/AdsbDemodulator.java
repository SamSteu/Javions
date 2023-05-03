/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        11.03.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Crc24;
import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.RawMessage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public final class AdsbDemodulator {
    private final PowerWindow window;
    private long actualTime = 0;
    private int actualSum1 = 0;
    private int nextSum1 = 0;
    private int lastSum1 = 0;
    private int actualSum2 = 0;
    private boolean messageAlreadyRead = false;
    private InputStream stream;
    private final static int TIME_TO_ADD = 100;
    private byte[] totalMessage = new byte[RawMessage.LENGTH];     //raw message in it

    /**
     * @param samplesStream input stream
     * @throws IOException
     */
    public AdsbDemodulator(InputStream samplesStream) throws IOException {
        window = new PowerWindow(samplesStream, 1200)  ;
        stream = samplesStream;
    }

    /**
     * @return the next valid rawMessage
     * @throws IOException
     */
    public RawMessage nextMessage() throws IOException{
        if (messageAlreadyRead){
            window.advanceBy(window.size());
            actualTime += window.size() * TIME_TO_ADD;
            lastSum1 = 0;
            messageAlreadyRead = false;
        }
        boolean continueLoop = true;
        //Continue while a message is found :
        while (continueLoop){
            boolean messageNotFound = true;

            //Search for the beginning of the message :
            while (messageNotFound){
                if (window.isNull()){
                    return null;
                }

                actualSum1 = window.get(0) + window.get(10) + window.get(35) + window.get(45);
                nextSum1 = window.get(1) + window.get(11) + window.get(36) + window.get(46);
                actualSum2 = window.get(5) + window.get(15) + window.get(20) + window.get(25) + window.get(30) + window.get(40);
                //Checks if we are ahead a message :
                if ((lastSum1 < actualSum1) && (actualSum1 > nextSum1) && (actualSum1 >= 2 * actualSum2)){
                    messageNotFound = false;
                }
                else{
                    //if the conditions for the beginning of a message is not fulfilled, advance the window,
                    //the time and put the last sum to the actual sum :
                    window.advance();
                    actualTime += TIME_TO_ADD;      //add 0.1 micro-second = 100 nanosecond
                    lastSum1 = actualSum1;
                }
            }
            //find the first octet :
            int actualIndex = 0;
            byte firstByte = 0;
            //We search the 8 first bits :
            for (int i = 0; i < Byte.SIZE; i++) {
                //add one if the conditions is fulfilled :
                if (!((window.get(80 + 10 * actualIndex)) < window.get(85 + 10 * actualIndex))){
                    firstByte++;
                }
                //we don't shift the last one :
                if (i != 7){
                    firstByte = (byte)(firstByte << 1);     //shift left in all cases
                }
                actualIndex++;
            }
            //checks the DF :
            if (RawMessage.size(firstByte) == RawMessage.LENGTH){
                totalMessage[0] = (byte)(Integer.toUnsignedLong(firstByte));        //add the first byte to the message
                //Loop on the list of bytes (except the first one) :
                for (int indexInTotalMessage = 1; indexInTotalMessage < 14; indexInTotalMessage++) {

                    byte newByte = 0;       //set the new byte to 0 :
                    //Loop 8 times (for each bit in the byte) :
                    for (int byteIndex = 0; byteIndex < 8; byteIndex++) {
                        //add 1 if the index at 80 + 10*byte is smaller than the index at 85 + 10*byte :
                        if (!((window.get(80 + 10 * (actualIndex))) < window.get(85 + 10 * (actualIndex)))){
                            newByte++;
                        }
                        //shift it left :
                        if (byteIndex != 7){
                            newByte = (byte)(newByte << 1);
                        }
                        actualIndex++;
                    }
                    //add the byte to the byte list :
                    totalMessage[indexInTotalMessage] = newByte;
                }
                messageAlreadyRead = true;
                if (RawMessage.of(actualTime, totalMessage) != null){
                    return new RawMessage(actualTime, new ByteString(totalMessage));
                }
            }
            //checks if we arrive at the end :
            if (!window.isFull()){
                continueLoop = false;
            }
            window.advance();
            actualTime += TIME_TO_ADD;      //add 0.1 micro-second = 100 nanosecond
            lastSum1 = actualSum1;
        }
        return null;
    }
}

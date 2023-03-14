/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */
package ch.epfl.javions.demodulation;
/*
 *	Author:      Samuel Steullet
 *	Date:        11.03.2023
 */

import ch.epfl.javions.ByteString;
import ch.epfl.javions.Units;
import ch.epfl.javions.adsb.RawMessage;

import java.io.IOException;
import java.io.InputStream;

public final class AdsbDemodulator {
    private PowerWindow window;
    private long actualTime = 0;

    /**
     *
     * @param samplesStream
     * @throws IOException
     */
    public AdsbDemodulator(InputStream samplesStream) throws IOException {
        window = new PowerWindow(samplesStream, 1200)  ;
    }

    public RawMessage nextMessage() throws IOException{
        boolean continueLoop = true;
        //Continue while a message is found :
        while (continueLoop){
            boolean messageNotFound = true;
            //int lastSum1 = window.get(0) + window.get(10) + window.get(35) + window.get(45);
            int lastSum1 = 0;
            int actualSum1 = 0;
            int nextSum1 = 0;
            int actualSum2 = 0;
            window.advance();
            actualTime += 100;          //add 0.1 micro-second = 100 nanosecond
            //Search for the beginning of the message :
            while (messageNotFound){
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
                    actualTime += 100;
                    lastSum1 = actualSum1;
                }
            }
            //find the first octet :
            byte[] totalMessage = new byte[14];
            int actualIndex = 0;
            byte firstByte = 0;
            //We search the 8 first bits :
            for (int i = 0; i < 8; i++) {
                //add one if the conditions is fulfilled :
                if (!((window.get(80 + 10 * actualIndex)) < window.get(85 + 10 * actualIndex))){
                    firstByte++;
                }
                firstByte = (byte)(firstByte << 1);     //shift left in all cases
                actualIndex++;
            }
            //checks the DF :
            if (actualTime == 8096200){
                System.out.println("ATTENTION");
            }
            if (RawMessage.size(firstByte) == RawMessage.LENGTH){
                totalMessage[0] = (byte)(Integer.toUnsignedLong(firstByte));        //add the first byte to the message
                //Loop on the list of bytes (except the first one) :
                for (int indexInTotalMessage = 1; indexInTotalMessage < 13; indexInTotalMessage++) {
                    byte newByte = 0;       //set the new byte to 0 :
                    //Loop 8 times (for each bit in the byte) :
                    for (int byteIndex = 0; byteIndex < 8; byteIndex++) {
                        //add 1 if the index at 80 + 10*byte is smaller than the index at 85 + 10*byte :
                        if (!((window.get(80 + 10 * (actualIndex))) < window.get(85 + 10 * (actualIndex)))){
                            newByte++;
                        }
                        //shift it left :
                        newByte = (byte)(newByte << 1);
                        actualIndex++;
                    }
                    //add the byte to the byte list :
                    totalMessage[indexInTotalMessage] = newByte;
                }
                window.advanceBy(window.size());
                return new RawMessage(actualTime, new ByteString(totalMessage));
            }
            //checks if we arrive at the end :
            if (!window.isFull()){
                continueLoop = false;
            }
        }
        return null;
    }
    void advance(int i) throws IOException {window.advanceBy(i);}
}

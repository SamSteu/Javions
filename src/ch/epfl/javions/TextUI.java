/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */
package ch.epfl.javions;
/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */

import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.gui.AircraftStateManager;
import ch.epfl.javions.gui.ObservableAircraftState;

import java.io.*;
import java.util.*;

public class TextUI {
    public static void main(String[] args) throws IOException {
        AircraftStateManager manager = new AircraftStateManager(new AircraftDatabase("resources/aircraft.zip"));
        List<RawMessage> allMessages = new ArrayList<>(getAllMessages());
        List<ObservableAircraftState> AllCorrectStates = new LinkedList<>();
        AddressComparator comparator = new AddressComparator();
        int index = 0;

        for (RawMessage message : allMessages) {
            manager.updateWithMessage(MessageParser.parse(message));
            AllCorrectStates.clear();
            for (ObservableAircraftState state : manager.states()) {
                AllCorrectStates.add(state);
            }
            AllCorrectStates.sort(comparator);
            clearTerminal();
            printAll(AllCorrectStates);
            index++;
        }
    }

    public static List<RawMessage> getAllMessages() {
        List<RawMessage> rawMessageList = new LinkedList<>();
        try (DataInputStream s = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("resources/messages_20230318_0915.bin")))) {
            byte[] bytes = new byte[RawMessage.LENGTH];
            while (true) {
                long timeStampNs = s.readLong();
                int bytesRead = s.readNBytes(bytes, 0, bytes.length);
                assert bytesRead == RawMessage.LENGTH;
                rawMessageList.add(RawMessage.of(timeStampNs, bytes));
            }
        } catch (EOFException e) { /* nothing to do */ } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return rawMessageList;
    }


    private static class AddressComparator
            implements Comparator<ObservableAircraftState> {
        @Override
        public int compare(ObservableAircraftState o1,
                           ObservableAircraftState o2) {
            String s1 = o1.getAddress().string();
            String s2 = o2.getAddress().string();
            return s1.compareTo(s2);
        }
    }

    private static void printAll(List<ObservableAircraftState> stateList) {
        System.out.println("OACI    Indicatif Immat.  Modèle             Longitude   Latitude   Alt.  Vit.");
        System.out.println("――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――――");
        for (ObservableAircraftState state : stateList) {
            if (state.getAircraftData() != null) {
                System.out.println(state.getAddress().string() + "  " + (state.getCallSign() == null ? "      " : state.getCallSign()) + "     " + state.getRegistration().string() + "  " +
                        state.getModel().substring(0, Math.min(state.getModel().length(), 16)) + "    " + Units.convert(state.getPosition().longitude(), Units.Angle.RADIAN, Units.Angle.DEGREE) +
                        "   " + Units.convert(state.getPosition().latitude(), Units.Angle.RADIAN, Units.Angle.DEGREE) + state.getAltitude() +
                        "   " + state.getVelocity() + " " + getArrow(state));
            }
        }
    }

    private static String getArrow(ObservableAircraftState state) {
        if ((state.getTrackOrHeading() <= Math.PI / 4.) || (state.getTrackOrHeading() >= ((7 * Math.PI) / 4.))) {
            return "↑";
        } else if ((state.getTrackOrHeading() > Math.PI / 4.) && (state.getTrackOrHeading() <= (3 * Math.PI) / 4.)) {
            return "→";
        } else if ((state.getTrackOrHeading() > (3 * Math.PI) / 4.) && (state.getTrackOrHeading() <= (5 * Math.PI) / 4.)) {
            return "↓";
        } else return "↑";
    }

    private static void clearTerminal() {
        String CSI = "\u001B[";
        String CLEAR_SCREEN = CSI + "2J";
        System.out.print(CLEAR_SCREEN);
    }
}

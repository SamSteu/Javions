/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        23.04.2023
 */

import ch.epfl.javions.adsb.AircraftStateAccumulator;
import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftData;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.aircraft.IcaoAddress;
import com.sun.javafx.collections.ObservableSetWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class AircraftStateManager {
    private final Map<IcaoAddress, AircraftStateAccumulator<ObservableAircraftState>> allPlaneStates;
    private ObservableSet<ObservableAircraftState> knownPositionPlane;
    private ObservableSet<ObservableAircraftState> knownPositionPlaneUnmodifiable;
    private AircraftDatabase dataBase;
    private long actualLastTime = 0;
    public AircraftStateManager(AircraftDatabase dataBase){
        this.dataBase = dataBase;
        allPlaneStates = new HashMap<>();
        knownPositionPlane = FXCollections.observableSet();
        knownPositionPlaneUnmodifiable = FXCollections.unmodifiableObservableSet(knownPositionPlane);
    }

    /**
     * @return an unmodifiable and observable set of the know positions planes
     */
    public ObservableSet<ObservableAircraftState> states(){
        return knownPositionPlaneUnmodifiable;
    }

    /**
     * update the stateSetter of the good plane
     * @param message received
     * @throws IOException
     */

    public void updateWithMessage(Message message) throws IOException {
        if (message != null){
            AircraftData planeInfo = dataBase.get(message.icaoAddress());
            //If the icao address isn't in the map with the plane states, put it in and update the stateSetter :
            if (!allPlaneStates.containsKey(message.icaoAddress())){
                allPlaneStates.put(message.icaoAddress(), new AircraftStateAccumulator<>(new ObservableAircraftState(message.icaoAddress(), planeInfo)));
                allPlaneStates.get(message.icaoAddress()).update(message);
            }
            //If the icao address is in the map, just update the stateSetter :
            else{
                allPlaneStates.get(message.icaoAddress()).update(message);
            }
            actualLastTime = message.timeStampNs();
            //add the state to the knownPositionState if the trajectory is defined :
            if (allPlaneStates.get(message.icaoAddress()).stateSetter().getTrajectory().size() != 0){
                knownPositionPlane.add(allPlaneStates.get(message.icaoAddress()).stateSetter());
            }
        }
    }

    /**
     * iterate the known position planes and remove then if there is no new message for at least 60 seconds
     */
    public void purge(){
        for (ObservableAircraftState state : knownPositionPlane){
            if (((actualLastTime - state.getLastMessageTimeStampNs()) / 10000000000.) >= 60){
                knownPositionPlane.remove(state);
                allPlaneStates.remove(state);
                break;
            }
        }
    }
}

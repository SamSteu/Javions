/*
 *	Author:      Samuel Steullet
 *	Date:        28.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        28.04.2023
 */

import javafx.beans.property.ObjectProperty;
import javafx.scene.layout.Pane;

public final class AircraftController {
    private final MapParameters parameters;
    private AircraftStateManager stateManager;
    private ObjectProperty<ObservableAircraftState> stateOfActualPlane;
    public AircraftController(MapParameters parameters, AircraftStateManager aircraftStates, ObjectProperty<ObservableAircraftState> actualPlaneState){
        this.parameters = parameters;
        stateManager = aircraftStates;
        stateOfActualPlane = actualPlaneState;
    }
    /*
    public Pane pane(){

    }*/
}

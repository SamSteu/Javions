/*
 *	Author:      Samuel Steullet
 *	Date:        28.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        28.04.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Units;
import ch.epfl.javions.WebMercator;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

/**
 * class that creates a pane containing all the aircraft that are in the observable set
 * of aircraft states with all it's bindings necessary and with the good look
 */
public final class AircraftController {
    private final MapParameters parameters;
    private final ObservableSet<ObservableAircraftState> allAircraftStates;
    private final ObjectProperty<ObservableAircraftState> stateOfActualPlane;
    private final Pane pane;
    private static final double DOUBLE_TRESHOLD = 0.00000001;
    private static final int ADDITIONAL_LABEL_SPACE = 4;
    private static final int MAXIMUM_LABEL_VIEW = 11;
    private static final double MAXIMUM_ALTITUDE = 12000d;

    /**
     * put a listener on the set of observable aircraft to add
     * or delete an airplane on the map when an aircraft is added or deleted
     * to the set
     * @param parameters of the map
     * @param aircraftStates : observable set of aircraft states used to know which plane
     *                       needs to be visible on the map
     * @param actualPlaneState : contains the aircraft state of the plane that we clicked on
     *                         used to show the trajectory and the label if needed
     */
    public AircraftController(MapParameters parameters, ObservableSet<ObservableAircraftState> aircraftStates, ObjectProperty<ObservableAircraftState> actualPlaneState){
        this.parameters = parameters;
        allAircraftStates = aircraftStates;
        stateOfActualPlane = actualPlaneState;

        pane = new Pane();
        //add the css sheet to the pane :
        pane.getStylesheets().add("aircraft.css");

        //useful to still move the map :
        pane.setPickOnBounds(false);

        //set the listener to detect when the set of planes is changing :
        allAircraftStates.addListener((SetChangeListener<ObservableAircraftState>) change -> {
            if (change.wasAdded()){
                addGroupPane(change.getElementAdded());
            }
            else{
                deleteGroupPane(change.getElementRemoved());
            }
        });

    }

    /**
     * @return the pane, to be placed on top of the map pane
     */
    public Pane pane(){
        return pane;
    }

    /**
     * adds the aircraft described by its ObservableAircraftState to the pane with
     * all it's bindings. This method calls a methode to create the trajectory group
     * and another method that create the group composed of the label and the icon
     * @param aircraftState to be added to the pane
     */
    private void addGroupPane(ObservableAircraftState aircraftState){
        //Creates the group :
        Group mainGroup = new Group();
        mainGroup.setId(aircraftState.getAddress().string());

        //make the binding for altitude (the higher planes is the most in front it will be drawn) :
        mainGroup.viewOrderProperty().bind(aircraftState.altitudeProperty().negate());

        //creates the trajectory group and add it to the main group :
        makeTrajectoryBindings(aircraftState, mainGroup);

        //creates the group containing the label group and the icon group
        //and add it to the main group :
        makeLabelIconBindings(aircraftState, mainGroup);

        //add the main group to the pane :
        pane.getChildren().add(mainGroup);
    }

    /**
     * remove the element with the same ICAO address than the state passed in argument
     * @param aircraftState to me removed
     */
    private void deleteGroupPane(ObservableAircraftState aircraftState){
        pane.getChildren().removeIf((e) -> e.getId().equals(aircraftState.getAddress().string()));
    }

    /**
     * make the group composed of the label group and the icon group with
     * all its bindings necessary to work
     * @param aircraftState of the plane
     */
    private void makeLabelIconBindings(ObservableAircraftState aircraftState, Group mainGroup){
        //creates the gruop composed of the label group and the icon group :
        Group labelIconGroup = new Group();

        //create bindings for position of plane according to zoom level, position of the top left corner of the screen
        //and the aircraft position
        labelIconGroup.layoutXProperty().bind(Bindings.createDoubleBinding(() ->
                        WebMercator.x(parameters.getZoom(), aircraftState.getPosition().longitude()) - parameters.getMinX(),
                parameters.minXProperty(),
                parameters.zoomProperty(),
                aircraftState.positionProperty()
        ));
        labelIconGroup.layoutYProperty().bind(Bindings.createDoubleBinding(() ->
                        WebMercator.y(parameters.getZoom(), aircraftState.getPosition().latitude()) - parameters.getMinY(),
                parameters.minYProperty(),
                parameters.zoomProperty(),
                aircraftState.positionProperty()
        ));

        //create mouse event :
        labelIconGroup.setOnMouseClicked(e -> stateOfActualPlane.set(aircraftState));

        //create the icon group
        iconGroup(aircraftState, labelIconGroup);

        //creates the label group :
        labelGroup(aircraftState, labelIconGroup);

        //add the group containing the icon group and the label group to the main group :
        mainGroup.getChildren().add(labelIconGroup);
    }

    /**
     * creates the label group and makes all the bindings necessary
     * @param aircraftState of the plane to add
     * @param labelIconGroup : group to add the label group at the end
     */
    public void labelGroup(ObservableAircraftState aircraftState, Group labelIconGroup){
        //create labelGroup :
        Group labelGroup = new Group();

        //add label style :
        labelGroup.getStyleClass().add("label");

        Text textLabel = new Text();
        Rectangle rectangle = new Rectangle();

        //add text and rectangle to group :
        labelGroup.getChildren().add(rectangle);
        labelGroup.getChildren().add(textLabel);

        //decides what to show (registration, callSign or OACI address) :
        String identifiactionPlane;
        if ((aircraftState.getRegistration() != null) && (!aircraftState.getRegistration().string().equals(""))){
            identifiactionPlane = aircraftState.getRegistration().string();
        }
        else if ((aircraftState.getCallSign() != null) && (!aircraftState.getCallSign().string().equals(""))){
            identifiactionPlane = aircraftState.getCallSign().string();
        }
        else{
            identifiactionPlane = aircraftState.getAddress().string();
        }

        //bind the text with the altitude and the speed
        //if the altitude or the velocity or the two are equal to 0, the speed or altitude is not defined
        //so we need to write a "?" instead of the value :
        textLabel.textProperty().bind(Bindings.createStringBinding(() ->
                        String.format("%s" + "\n" + (Math.abs(aircraftState.getVelocity()) < DOUBLE_TRESHOLD ? "%s km/h" : "%.0f km/h") +
                                        "\u2002" + (Math.abs(aircraftState.getAltitude()) < DOUBLE_TRESHOLD ? "%s m" : "%.0f m"),
                                        identifiactionPlane, (Math.abs(aircraftState.getVelocity()) < DOUBLE_TRESHOLD ? "?" :
                                        Units.convert(aircraftState.getVelocity(), Units.Speed.METER_PER_SECOND,
                                        Units.Speed.KILOMETER_PER_HOUR)),
                                        (Math.abs(aircraftState.getAltitude()) < DOUBLE_TRESHOLD ? "?" : aircraftState.getAltitude())),
                                        aircraftState.altitudeProperty(), aircraftState.velocityProperty()));

        //bind the rectangle with the height and width of the text :
        rectangle.widthProperty().bind(
                textLabel.layoutBoundsProperty().map(b -> b.getWidth() + ADDITIONAL_LABEL_SPACE));
        rectangle.heightProperty().bind(
                textLabel.layoutBoundsProperty().map(b -> b.getHeight() + ADDITIONAL_LABEL_SPACE));

        //bind to set visible (visible if the plane is selected or if the zoom level is bigger
        // or equal to 11) :
        labelGroup.visibleProperty().bind(Bindings.createBooleanBinding(() -> {
            if (stateOfActualPlane.get() == null){
                return parameters.getZoom() >= MAXIMUM_LABEL_VIEW;
            }
            else if (stateOfActualPlane.get().getAddress().string().equals(aircraftState.getAddress().string())){
                return true;
            }
            else return parameters.getZoom() >= MAXIMUM_LABEL_VIEW;
        }, parameters.zoomProperty(), stateOfActualPlane));

        //add labelGroup to labelIconGroup :
        labelIconGroup.getChildren().add(labelGroup);
    }

    /**
     * creates the trajectory group with all it's necessary bindings and add it to the main group
     * @param aircraftState to be added
     * @param maingroup to add the trajectory group to
     */
    private void makeTrajectoryBindings(ObservableAircraftState aircraftState, Group maingroup){
        //creates the trajectory group :
        Group trajectoryGroup = new Group();

        //add css :
        trajectoryGroup.getStyleClass().add("trajectory");

        //the trajectory is not visible by default (only if we select the plane) :
        trajectoryGroup.setVisible(false);

        //set the group to visible if the plane selected is this plane :
        stateOfActualPlane.addListener((o, oV, nV) -> {
            if (stateOfActualPlane.get().getAddress().string().equals(aircraftState.getAddress().string())){
                trajectoryGroup.setVisible(true);
                drawLinesForTrajectory(aircraftState, trajectoryGroup);
            }else trajectoryGroup.setVisible(false);});

        //add all listeners to redraw the lines (if the top left corner of the map moves, if the
        // zoom level change or if the size of the trajectory list changes) :
        parameters.minYProperty().addListener((o, oV, nV) -> drawLinesForTrajectory(aircraftState, trajectoryGroup));
        parameters.minXProperty().addListener((o, oV, nV) -> drawLinesForTrajectory(aircraftState, trajectoryGroup));
        parameters.zoomProperty().addListener((o, oV, nV) -> drawLinesForTrajectory(aircraftState, trajectoryGroup));
        aircraftState.getTrajectory().addListener((ListChangeListener<? super ObservableAircraftState.AirbornePos>) (e) ->
            drawLinesForTrajectory(aircraftState, trajectoryGroup));

        //add the trajectory group to the main group :
        maingroup.getChildren().add(trajectoryGroup);
    }

    /**
     * method used to redraw the lines of the trajectory with the right
     * color or color gradiant, need to be used when the list of trajectory changes
     * or when the parameters of the map changes (zoom level or position)
     * @param aircraftState to draw trajectory
     * @param trajectoryGroup : group containing the trajectory
     */
    private void drawLinesForTrajectory(ObservableAircraftState aircraftState, Group trajectoryGroup){
        if (trajectoryGroup.isVisible()){
            trajectoryGroup.getChildren().clear();
            ObservableAircraftState.AirbornePos lastPos = null;
            boolean firstPos = true;
            for (ObservableAircraftState.AirbornePos position : aircraftState.getTrajectory()){
                if (firstPos){
                    lastPos = position;
                    firstPos = false;
                    continue;
                }
                Line line = new Line(WebMercator.x(parameters.getZoom(), lastPos.pos().longitude()) - parameters.getMinX(),
                        WebMercator.y(parameters.getZoom(), lastPos.pos().latitude())  - parameters.getMinY(),
                        WebMercator.x(parameters.getZoom(), position.pos().longitude()) - parameters.getMinX(),
                        WebMercator.y(parameters.getZoom(), position.pos().latitude()) - parameters.getMinY());
                if ((Math.abs(lastPos.altitude() - position.altitude()) < 1)){
                    line.setStroke(ColorRamp.PLASMA.at(Math.cbrt(position.altitude() / MAXIMUM_ALTITUDE)));
                }
                else{
                    Stop s1 = new Stop(0, ColorRamp.PLASMA.at(Math.cbrt(lastPos.altitude() / MAXIMUM_ALTITUDE)));
                    Stop s2 = new Stop(1, ColorRamp.PLASMA.at(Math.cbrt(position.altitude() / MAXIMUM_ALTITUDE)));
                    line.setStroke(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, s1, s2));
                }
                lastPos = position;

                //add to group :
                trajectoryGroup.getChildren().add(line);
            }
        }
    }

    /**
     * creates the group icon with it's svg path and the necessary bindings for it to work
     * @param aircraftState to be added
     * @param labelIconGroup  to add the icon group
     */
    private void iconGroup(ObservableAircraftState aircraftState, Group labelIconGroup){
        //creates the svg path used for the icon :
        SVGPath svgPath = new SVGPath();

        //set the color  or the icon at the beginning (for planes that doesn't change altitude) :
        svgPath.setFill(ColorRamp.PLASMA.at(Math.cbrt(aircraftState.getAltitude() / MAXIMUM_ALTITUDE)));

        //create the icon according to the plane's characteristics :
        AircraftIcon icon = AircraftIcon.iconFor(aircraftState.getTypeDesignator(), aircraftState.getDescription(),
                aircraftState.getCategory(), aircraftState.getTurbulenceCategory());

        //put the icon in the svgPath :
        svgPath.setContent(icon.svgPath());

        //add aircraft style to the svg path :
        svgPath.getStyleClass().add("aircraft");

        //create bindings for rotation :
        svgPath.rotateProperty().bind(Bindings.createDoubleBinding(() -> {
            if (icon.canRotate()){
                return Units.convertTo(aircraftState.getTrackOrHeading(), Units.Angle.DEGREE);
            }
            else return 0d;
        }, aircraftState.trackOrHeadingProperty()));

        //create bindings to fill the plane :
        aircraftState.altitudeProperty().addListener((v, oV, nV) -> {
            svgPath.setFill(ColorRamp.PLASMA.at(Math.cbrt(aircraftState.getAltitude() / MAXIMUM_ALTITUDE)));
        });

        //add the svgPath to the group containing the icon and the label :
        labelIconGroup.getChildren().add(svgPath);
    }
}

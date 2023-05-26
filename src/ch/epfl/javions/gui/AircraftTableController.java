/*
 *	Author:      Samuel Steullet
 *	Date:        07.05.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        07.05.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.Units;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.util.Callback;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * class that take care of the table containing all the planes. Creates all
 * the bindings necessary to update this table with the states of the planes.
 */
public final class AircraftTableController {
    private static final int WIDTH_PREF_OACI = 60;
    private static final int WIDTH_PREF_CALLSIGN = 70;
    private static final int WIDTH_PREF_REGISTRATION = 90;
    private static final int WIDTH_PREF_MODEL = 230;
    private static final int WIDTH_PREF_TYPE_DESIGNATOR = 50;
    private static final int WIDTH_PREF_DESCRIPTION = 70;
    private static final int DOUBLE_CLICK = 2;
    private static final int MAX_LONGITUDE_LATITUDE_DIGIT = 4;
    private static final int MAX_ALTITUDE_VELOCITY_DIGIT = 0;
    private ObservableSet<ObservableAircraftState> allAircraftStates;
    private ObjectProperty<ObservableAircraftState> actualAircraftState;
    private final TableView<ObservableAircraftState> tableView;
    private ObservableList<ObservableAircraftState> allAircraftStatesList;
    private Consumer<ObservableAircraftState> aircraftStateConsumer;

    /**
     * add the bindings necessary to update the table (observable set of aircraft states,
     * selected aircraft state, double click)
     * @param allAircraftStates : observable set of aircraft states
     * @param actualAircraftState : property that contains the selected aircraft
     */
    public AircraftTableController(ObservableSet<ObservableAircraftState> allAircraftStates, ObjectProperty<ObservableAircraftState> actualAircraftState){
        this.allAircraftStates = allAircraftStates;
        this.actualAircraftState = actualAircraftState;

        allAircraftStatesList = FXCollections.observableArrayList();

        aircraftStateConsumer = null;

        tableView = new TableView<>(allAircraftStatesList);
        tableView.getStylesheets().add("table.css");

        allAircraftStates.addListener((SetChangeListener<ObservableAircraftState>) change -> {
            if (change.wasAdded()){
                allAircraftStatesList.add(change.getElementAdded());
            }
            else allAircraftStatesList.remove(change.getElementRemoved());
        });

        //set the size of the table's column :
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS);

        //set the button visible :
        tableView.setTableMenuButtonVisible(true);

        createStringColumn();

        createDoubleColumn();

        //when the actual aircraft state change, select the new one in the table
        //and scroll to the selected aircraft :
        actualAircraftState.addListener((o, oV, nV) -> {
            tableView.getSelectionModel().select(nV);
            tableView.scrollTo(nV);
        });

        //set the actual aircraft state when it has been selected in the table :
        tableView.getSelectionModel().selectedItemProperty().addListener((o, oV, nV) -> actualAircraftState.set(nV));

        //take care of doubleClicking :
        tableView.setOnMouseClicked((e) -> {
            if ((e.getClickCount() == DOUBLE_CLICK) && (e.getButton() == MouseButton.PRIMARY) &&
                    (aircraftStateConsumer != null) && (actualAircraftState != null)){
                aircraftStateConsumer.accept(actualAircraftState.get());
            }
        });

    }

    /**
     * method used in the constructor to create all the column containing strings (OACI, callSign,
     * registration, model, type designator and description) with their respective
     * width and a lexical comparator. Then add all these column to the TableView
     */
    private void createStringColumn(){
        //creates the OACI column :
        createOneStringColumn(WIDTH_PREF_OACI, f -> new ReadOnlyObjectWrapper<>(f.getAddress().string()), "OACI");

        //creates the callSign column :
        createOneStringColumn(WIDTH_PREF_CALLSIGN, f -> f.callSignProperty().map(g -> f.getCallSign().string()), "Indicatif");

        //Creates the register column :
        createOneStringColumn(WIDTH_PREF_REGISTRATION, f -> new ReadOnlyObjectWrapper<>(f.getRegistration() == null ?
                null : f.getRegistration().string()), "Immatriculation");

        //Creates the model column :
        createOneStringColumn(WIDTH_PREF_MODEL, f -> new ReadOnlyObjectWrapper<>(f.getModel()), "Modèle");

        //creates the type column :
        createOneStringColumn(WIDTH_PREF_TYPE_DESIGNATOR, f -> new ReadOnlyObjectWrapper<>(f.getTypeDesignator().string()), "Type");

        //creates the description column :
        createOneStringColumn(WIDTH_PREF_DESCRIPTION, f -> new ReadOnlyObjectWrapper<>(f.getDescription().string()), "Description");
    }

    /**
     * method used in createStringColumn to create each individual string column
     * @param width preference of the column
     * @param function that takes an ObservableAircraftState and returns an ObservableValue<String>
     * @param title of the column
     */
    private void createOneStringColumn(int width, Function<ObservableAircraftState, ObservableValue<String>> function, String title){
        //creates the OACI column :
        TableColumn<ObservableAircraftState, String> column = new TableColumn<>(title);
        column.setCellValueFactory(e -> function.apply(e.getValue()));
        column.setPrefWidth(width);
        column.setComparator(Comparator.comparing(o -> (o == null ? "" : o)));

        tableView.getColumns().add(column);
    }

    /**
     * method used in the constructor to create all the numeric columns (longitude, latitude, altitude and velocity)
     * with their respective comparators. Adds also the "numeric" style class to each column and add each column to
     * the TableView
     */
    private void createDoubleColumn() {
        //creates longitude column :
        createOneDoubleColumn(MAX_LONGITUDE_LATITUDE_DIGIT, "Longitude (°)", f -> f.positionProperty().map(g -> f.getPosition().longitude()),
                Units.Angle.RADIAN, Units.Angle.DEGREE);

        //creates latitude column :
        createOneDoubleColumn(MAX_LONGITUDE_LATITUDE_DIGIT, "Latitude (°)", f -> f.positionProperty().map(g -> f.getPosition().latitude()),
                Units.Angle.RADIAN, Units.Angle.DEGREE);

        //creates altitude column :
        createOneDoubleColumn(MAX_ALTITUDE_VELOCITY_DIGIT, "Altitude (m)", f -> f.altitudeProperty().map(g -> f.getAltitude()), 1, 1);

        //creates velocity column :
        createOneDoubleColumn(MAX_ALTITUDE_VELOCITY_DIGIT, "Vitesse (km/h)", f -> f.velocityProperty().map(g -> f.getVelocity()),
                Units.Speed.METER_PER_SECOND, Units.Speed.KILOMETER_PER_HOUR);
    }

    /**
     * method used to create one column with numbers, creates its formatter, binds its value and convert the value.
     * Then creates the comparator. If no conversion needed, toUnit and fromUnit are 1
     * @param maximumDigits after the comma to be shown
     * @param title of the column
     * @param function that takes an ObservableAircraftState and returns the good property (Double)
     * @param convertFrom : unit from where to convert
     * @param convertTo : unit to where we want to convert
     */
    private void createOneDoubleColumn(int maximumDigits, String title, Function<ObservableAircraftState, ObservableValue<Double>> function, double convertFrom, double convertTo){
        NumberFormat numberFormatter = NumberFormat.getInstance();
        numberFormatter.setMaximumFractionDigits(maximumDigits);

        //creates latitude column :
        TableColumn<ObservableAircraftState, String> column = new TableColumn<>(title);
        column.setCellValueFactory(e -> {
            StringProperty longitudeStringProperty = new SimpleStringProperty();
            longitudeStringProperty.bind(Bindings.createStringBinding(() ->
                            numberFormatter.format(Units.convert(function.apply(e.getValue()).getValue(), convertFrom, convertTo)).equals("0") ?
                                    null : numberFormatter.format(Units.convert(function.apply(e.getValue()).getValue(), convertFrom, convertTo)),
                    function.apply(e.getValue()))
            );
            return longitudeStringProperty;
        });

        //creates latitude comparator :
        column.setComparator((o1, o2) -> {
            try {
                return Double.compare(numberFormatter.parse(o1).doubleValue(), numberFormatter.parse(o2).doubleValue());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        });
        column.getStyleClass().add("numeric");
        tableView.getColumns().add(column);
    }
    /**
     * @return the table view
     */
    public TableView pane(){return tableView;}

    /**
     * set the consumer attribute to the consumer passed in argument
     * @param aircraftStateConsumer : new consumer
     */
    public void setOnDoubleClick(Consumer<ObservableAircraftState> aircraftStateConsumer){
        this.aircraftStateConsumer = aircraftStateConsumer;
    }
}

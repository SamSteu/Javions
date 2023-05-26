/*
 *	Author:      Samuel Steullet
 *	Date:        11.05.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        11.05.
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.adsb.Message;
import ch.epfl.javions.adsb.MessageParser;
import ch.epfl.javions.adsb.RawMessage;
import ch.epfl.javions.aircraft.AircraftDatabase;
import ch.epfl.javions.demodulation.AdsbDemodulator;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * main class that contains the map, the table controller and the line seperating the 2.
 * This class also creates a separate Thread that read the messages
 */
public final class main extends Application {
    private static final String BASE_AIRCRAFT = "/aircraft.zip";
    private static final int INITIAL_ZOOM = 8;
    private static final int INITIAL_X = 33_530;
    private static final int INITIAL_Y = 23_070;
    private static final int MIN_WIDTH_FOR_WINDOW = 800;
    private static final int MIN_HEIGHT_FOR_WINDOW = 600;
    private static final int DELAY_BETWEEN_PURGE = 1;
    private static final int DIVISOR_FROM_PS_TO_MS = 1_000_000;
    private static final String MEMORY_DISK = "tile-cache";
    private static final String SERVER_NAME = "tile.openstreetmap.org";
    private SplitPane mainPane;
    private boolean isReadByRadio;
    private long startTime = 0;
    private ObjectProperty<ObservableAircraftState> actualAircraftState;
    private long lastTimePurge;
    private boolean alreadyPurged = false;
    private ConcurrentLinkedQueue<RawMessage> sharedQueue;

    /**
     * launch the arguments, if there is no arguments, launch from the System.in (radio), if
     * there is, launch from the file placed in the first index of the arguments
     * @param args to launch
     */
    public static void main(String[] args) {launch(args);}

    /**
     * method that creates all the classes used to create the application (tileManager,
     * AircraftDataBase, mapParameters, stateManager, aircraftController, baseMapController,
     * statusLineController, aircraftTableController).
     * Create also a ConcurrentLinkedQueue that is shared between the main thread and the demodulator thread
     * used to store the messages
     * Start the demodulator thread
     * Create an animation
     * @param primaryStage the primary stage for this application, onto which
     * the application scene can be set.
     * Applications may create other stages, if needed, but they will not be
     * primary stages.
     * @throws URISyntaxException
     * @throws IOException
     */
    public void start(Stage primaryStage) throws URISyntaxException, IOException {
        actualAircraftState = new SimpleObjectProperty<>();

        //create database :
        URL u = getClass().getResource(BASE_AIRCRAFT);
        assert u != null;
        Path p = Path.of(u.toURI());
        AircraftDatabase dataBase = new AircraftDatabase(p.toString());


        TileManager tileManager = new TileManager(Path.of(MEMORY_DISK), SERVER_NAME);
        MapParameters mapParameters = new MapParameters(INITIAL_ZOOM, INITIAL_X, INITIAL_Y);
        AircraftStateManager stateManager = new AircraftStateManager(dataBase);

        AircraftController aircraftController = new AircraftController(mapParameters, stateManager.states(), actualAircraftState);
        BaseMapController mapController = new BaseMapController(tileManager, mapParameters);
        StatusLineController lineController = new StatusLineController();
        AircraftTableController  tableController = new AircraftTableController(stateManager.states(), actualAircraftState);



        //resize the window and set the title :
        primaryStage.setMinWidth(MIN_WIDTH_FOR_WINDOW);
        primaryStage.setMinHeight(MIN_HEIGHT_FOR_WINDOW);
        primaryStage.setTitle("Javions");


        sharedQueue = new ConcurrentLinkedQueue<>();

        //create stackPane containing the pane of the map and the aircraft :
        StackPane stackPane = new StackPane(mapController.pane(), aircraftController.pane());

        //creates the borderPane containing the pane of the table controller and the line status :
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(tableController.pane());
        borderPane.setTop(lineController.pane());


        mainPane = new SplitPane(stackPane, borderPane);
        //set the main pane to vertical
        mainPane.setOrientation(Orientation.VERTICAL);

        primaryStage.setScene(new Scene(mainPane));
        primaryStage.show();


        //when there is no parameters passed at the execution of the program, the System.in input is read :
        if (getParameters().getRaw().size() == 0){
            isReadByRadio = true;
        }
        //if a parameter is passed, the demodulator reads from the file name passed in argument :
        else {
            isReadByRadio = false;
        }

        tableController.setOnDoubleClick(aircraftState -> {
            if (aircraftState != null){
                mapController.centerOn(aircraftState.getPosition());
            }
        });

        Thread adbsThread = new Thread(() -> {
            try {
                startAdsbThread();
            }
            catch (IOException | InterruptedException e) {throw new RuntimeException(e);}
        });
        adbsThread.setDaemon(true);
        adbsThread.start();

        /**
        * anonymous class that updates the messages and the stateLineController
        */
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                try {
                    if (sharedQueue.size() != 0){
                        Message m;
                        if ((m = MessageParser.parse(sharedQueue.poll())) != null){
                            stateManager.updateWithMessage(m);
                            lineController.messageCountProperty().set(lineController.messageCountProperty().getValue() + 1);
                            lineController.aircraftCountProperty().bind(Bindings.createIntegerBinding(() -> stateManager.states().size(), stateManager.states()));
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                if (!alreadyPurged){
                    lastTimePurge = System.currentTimeMillis();
                    alreadyPurged = true;
                }
                //clear the planes if needed :
                if ((System.currentTimeMillis() - lastTimePurge) / 1000d >= DELAY_BETWEEN_PURGE){
                    stateManager.purge();
                    lastTimePurge = System.currentTimeMillis();
                }
            }
        }.start();
    }

    /**
     * method that reads the messages from the radio or from the file depending on the
     * arguments passed in the args.
     * If the method reads the messages from the file, wait the right amount of time to
     * represent the reality
     * @throws IOException
     * @throws InterruptedException
     */
    private void startAdsbThread() throws IOException, InterruptedException {

        startTime = System.currentTimeMillis();
        long actualTime;

        //read from the file :
        RawMessage actualMessage;
        if (!isReadByRadio){
            try (DataInputStream inputStream = new DataInputStream(
                    new BufferedInputStream(
                            new FileInputStream("resources/" + getParameters().getRaw().get(0))))){
                boolean notAtTheEnd = true;
                byte[] bytes = new byte[RawMessage.LENGTH];

                long timeInFile;

                while (notAtTheEnd){
                    timeInFile = inputStream.readLong();
                    actualTime = System.currentTimeMillis();

                    //sleep the right amount of time :
                    if (actualTime - startTime < timeInFile / DIVISOR_FROM_PS_TO_MS){
                        Thread.sleep(((timeInFile / DIVISOR_FROM_PS_TO_MS)) - actualTime + startTime);
                    }

                    int numberBytesRead = inputStream.readNBytes(bytes, 0, RawMessage.LENGTH);
                    if (numberBytesRead != RawMessage.LENGTH){
                        notAtTheEnd = false;
                    }
                    else {
                        RawMessage message;
                        if ((message = RawMessage.of(timeInFile, bytes)) != null){
                            sharedQueue.add(message);
                        }
                    }
                }
            }
        }
        //read from the radio :
        else{
            AdsbDemodulator demodulator = new AdsbDemodulator(System.in);
            while ((actualMessage = demodulator.nextMessage()) != null){
                sharedQueue.add(actualMessage);
            }
        }
    }
}

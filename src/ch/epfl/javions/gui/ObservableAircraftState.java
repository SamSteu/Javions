/*
 *	Author:      Samuel Steullet
 *	Date:        22.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        22.04.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.adsb.AircraftStateSetter;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Class that represents the state of an aircraft using a javafx bean. Every
 * attribute is in a property so they have a readOnly getter, a property getter and
 * a getter for the value.
 */
public final class ObservableAircraftState implements AircraftStateSetter {
    private boolean timeHasntChange = true;
    private LongProperty lastMessageTimeStampNs;
    private long messageBeforeTimeStamps;
    private IntegerProperty category;
    private ObjectProperty<CallSign> callSign;
    private ObjectProperty<GeoPos> position;
    private DoubleProperty altitude;
    private DoubleProperty velocity;
    private DoubleProperty trackOrHeading;
    private ObjectProperty<IcaoAddress> OACIAddress;
    private ObjectProperty<AircraftData> aircraftData;
    private ObservableList<AirbornePos> modifiableTrajectoryList;
    private ObservableList<AirbornePos> unmodifiableTrajectoryList;

    /**
     * Initialize the oaci, aircraftData, lastMessageTimeStamps, category, callSign,
     * position, altitude, velocity and trackOrHeading properties
     * Set the OACI address and the aircraftData
     * create the modifiable observable list and the unmodifiable observable list containing
     * the modifiable observable list (to be returned in the getter)
     * @param address ICAO of the plane
     * @param data of the plane linked to the oaci address
     */

    public ObservableAircraftState(IcaoAddress address, AircraftData data){
        //Initialise all the properties :
        OACIAddress = new SimpleObjectProperty<>();
        aircraftData = new SimpleObjectProperty<>();
        lastMessageTimeStampNs = new SimpleLongProperty();
        messageBeforeTimeStamps = 0;
        category = new SimpleIntegerProperty();
        callSign = new SimpleObjectProperty<>();
        position = new SimpleObjectProperty<>();
        altitude = new SimpleDoubleProperty();
        velocity = new SimpleDoubleProperty();
        trackOrHeading = new SimpleDoubleProperty();

        //set the arguments into the properties :
        OACIAddress.set(address);
        aircraftData.set(data);

        //initialise the trajectory attributes :
        modifiableTrajectoryList = FXCollections.observableArrayList();
        unmodifiableTrajectoryList = FXCollections.unmodifiableObservableList(modifiableTrajectoryList);
    }

    /**
     * @return the unmodifiable trajectory list
     */
    public ObservableList<AirbornePos> getTrajectory(){
        return unmodifiableTrajectoryList;
    }

    /**
     * set the new time and store the last time
     * @param timeStampNs : new time of the the message
     */
    @Override
    public void setLastMessageTimeStampNs(long timeStampNs) {
        if (timeHasntChange){
            lastMessageTimeStampNs.set(timeStampNs);
            timeHasntChange = false;
        }
        else{
            messageBeforeTimeStamps = lastMessageTimeStampNs.get();
            lastMessageTimeStampNs.set(timeStampNs);
            timeHasntChange = true;
        }
    }

    /**
     * @return the property of the last message of the plane
     */
    public ReadOnlyLongProperty lastMessageTimeStampNsProperty(){return lastMessageTimeStampNs;}

    /**
     * @return the time of the last message
     */
    public long getLastMessageTimeStampNs(){return lastMessageTimeStampNs.get();}

    /**
     * set the categoty
     * @param category : new category
     */
    @Override
    public void setCategory(int category) {this.category.set(category);}

    /**
     * @return the property of the plane's category in readOnly mode
     */
    public ReadOnlyIntegerProperty categoryProperty(){return category;}

    /**
     * @return the category of the plane
     */
    public int getCategory(){return category.get();}

    /**
     * set the callSign
     * @param callSign : new callSign
     */
    @Override
    public void setCallSign(CallSign callSign) {this.callSign.set(callSign);}

    /**
     * @return the callSign's property in ReadOnly mode
     */
    public ReadOnlyObjectProperty callSignProperty(){return callSign;}

    /**
     * @return callSign of the plane
     */
    public CallSign getCallSign(){return callSign.get();}

    /**
     * set the new position of the plane, if the altitude is known, add a new AirbornePos
     * to the modifiable trajectory list
     * @param position : new position
     */
    @Override
    public void setPosition(GeoPos position) {
        this.position.set(position);
        //if the altitude is known :
        if (!(Math.abs(altitude.get()) < 0.00001)){
            modifiableTrajectoryList.add(new AirbornePos(position, altitude.get()));
        }
    }

    /**
     * @return the position's property of the plane in readOnly mode
     */
    public ReadOnlyObjectProperty positionProperty(){return position;}

    /**
     * @return the GeoPos of the plane
     */
    public GeoPos getPosition(){return position.get();}

    /**
     * set the new altitude of the plane
     * add a new AirbornPos to the modifiable trajectory list if the position is not null
     *
     * @param altitude : new altitude
     */
    @Override
    public void setAltitude(double altitude) {
        this.altitude.set(altitude);
        if (position.get() != null){
            if (modifiableTrajectoryList.size() == 0){
                modifiableTrajectoryList.add(new AirbornePos(position.get(), altitude));
            }
            else if (lastMessageTimeStampNs.get() == messageBeforeTimeStamps){
                modifiableTrajectoryList.set(modifiableTrajectoryList.size() - 1, new AirbornePos(position.get(), altitude));
            }
        }
    }

    /**
     * @return the altitude's property of the plane in readOnly mode
     */
    public ReadOnlyDoubleProperty altitudeProperty(){return altitude;}

    /**
     * @return the altitude of the plane
     */
    public double getAltitude(){return altitude.get();}

    /**
     * set the new velocity of the plane
     * @param velocity : new speed
     */
    @Override
    public void setVelocity(double velocity) {this.velocity.set(velocity);}

    /**
     @return the property of the plane's velocity in readOnly mode
     */
    public ReadOnlyDoubleProperty velocityProperty(){return velocity;}

    /**
     * @return the velocity of the plane
     */
    public double getVelocity(){return velocity.get();}

    /**
     * set the new trackOrHeading of the plane
     * @param trackOrHeading : new direction
     */
    @Override
    public void setTrackOrHeading(double trackOrHeading) {this.trackOrHeading.set(trackOrHeading);}

    /**
     * @return the property of trackOrHeading in readOnly mode
     */
    public ReadOnlyDoubleProperty trackOrHeadingProperty(){return trackOrHeading;}

    /**
     * @return direction of the plane
     */
    public double getTrackOrHeading(){return trackOrHeading.get();}



    /**
     * @return the registration of the plane
     */
    public AircraftRegistration getRegistration(){return aircraftData.get() == null ? null : aircraftData.get().registration();}

    /**
     * @return the type designator of the plane
     */
    public AircraftTypeDesignator getTypeDesignator(){return aircraftData.get() == null ? new AircraftTypeDesignator("") : aircraftData.get().typeDesignator();}

    /**
     * @return the model of the plane
     */
    public String getModel(){return aircraftData.get() == null ? null : aircraftData.get().model();}

    /**
     * @return the description of the plane
     */
    public AircraftDescription getDescription(){return aircraftData.get() == null ? new AircraftDescription("") : aircraftData.get().description();}

    /**
     * @return the turbullences around the plane
     */
    public WakeTurbulenceCategory getTurbulenceCategory(){return aircraftData.get() == null ? WakeTurbulenceCategory.UNKNOWN : aircraftData.get().wakeTurbulenceCategory();}

    /**
     * @return the data of the plane
     */
    public AircraftData getAircraftData(){return aircraftData.get();}

    /**
     * @return the icao address of the plane
     */
    public IcaoAddress getAddress(){
        return OACIAddress.get();
    }

    /**
     * record used to represent the position
     * @param pos of the plane
     * @param altitude of the plane
     */
    public record AirbornePos(GeoPos pos, double altitude){
        /**
         * Constructor that checks if the altitude is positive
         * @param pos of the plane
         * @param altitude of the plane
         * @throws IllegalArgumentException if the altitude is negative
         */
        public AirbornePos{
            Preconditions.checkArgument(altitude > 0);
        }
    }
}

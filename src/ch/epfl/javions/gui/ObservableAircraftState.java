/*
 *	Author:      Samuel Steullet
 *	Date:        22.04.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        22.04.2023
 */

import ch.epfl.javions.GeoPos;
import ch.epfl.javions.Preconditions;
import ch.epfl.javions.adsb.AircraftStateSetter;
import ch.epfl.javions.adsb.CallSign;
import ch.epfl.javions.aircraft.*;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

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

    public ObservableList<AirbornePos> getTrajectory(){
        return unmodifiableTrajectoryList;
    }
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


    @Override
    public void setCategory(int category) {this.category.set(category);}

    /**
     * @return the property of the plane's category
     */
    public ReadOnlyIntegerProperty categoryProperty(){return category;}

    /**
     * @return the category of the plane
     */
    public int getCategory(){return category.get();}


    @Override
    public void setCallSign(CallSign callSign) {this.callSign.set(callSign);}

    /**
     * @return the callSign's property
     */
    public ReadOnlyObjectProperty callSignProperty(){return callSign;}

    /**
     * @return callSign of the plane
     */
    public CallSign getCallSign(){return callSign.get();}


    @Override
    public void setPosition(GeoPos position) {
        this.position.set(position);
        //if the altitude is known :
        if (!(Math.abs(altitude.get()) < 0.00001)){
            modifiableTrajectoryList.add(new AirbornePos(position, altitude.get()));
        }

        /*
        this.position.set(position);
        //if the trajectory list is null or the position is different than the last position, add a new arbornePos :
        if (modifiableTrajectoryList.size() == 0){
            modifiableTrajectoryList.add(new AirbornePos(position, altitude.get()));
        }
        else if (!((Math.abs(position.latitude() - modifiableTrajectoryList.get(modifiableTrajectoryList.size() - 1).pos.latitude()) < 0.0000000001) &&
            (Math.abs(position.longitude() - modifiableTrajectoryList.get(modifiableTrajectoryList.size() - 1).pos.longitude()) < 0.0000000001))){
            modifiableTrajectoryList.add(new AirbornePos(position, altitude.get()));
        }
        //if the last message timeStamp is the same than the actual timeStampMessage, change the last trajectory :
        if (lastMessageTimeStampNs.get() == messageBeforeTimeStamps){
            modifiableTrajectoryList.set(modifiableTrajectoryList.size() - 1, new AirbornePos(position, altitude.get()));
        }*/
    }

    /**
     * @return the position's property of the plane
     */
    public ReadOnlyObjectProperty positionProperty(){return position;}

    /**
     * @return the GeoPos of the plane
     */
    public GeoPos getPosition(){return position.get();}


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


        /*
        this.altitude.set(altitude);
        //if the last message timeStamp is the same than the actual timeStampMessage, change the last trajectory :
        if (lastMessageTimeStampNs.get() == messageBeforeTimeStamps){
            modifiableTrajectoryList.set(modifiableTrajectoryList.size() - 1, new AirbornePos(position.get(), altitude));
        }*/
    }

    /**
     * @return the altitude's property of the plane
     */
    public ReadOnlyDoubleProperty altitudeProperty(){return altitude;}

    /**
     * @return the altitude of the plane
     */
    public double getAltitude(){return altitude.get();}


    @Override
    public void setVelocity(double velocity) {this.velocity.set(velocity);}

    /**
     @return the property of the plane's velocity
     */
    public ReadOnlyDoubleProperty velocityProperty(){return velocity;}

    /**
     * @return the velocity of the plane
     */
    public double getVelocity(){return velocity.get();}


    @Override
    public void setTrackOrHeading(double trackOrHeading) {this.trackOrHeading.set(trackOrHeading);}

    /**
     * @return the property of trackOrHeading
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
    public AircraftData getAircraftData(){return aircraftData.get();}
    public IcaoAddress getAddress(){
        return OACIAddress.get();
    }
    public record AirbornePos(GeoPos pos, double altitude){
        public AirbornePos{
            Preconditions.checkArgument(altitude > 0);
        }
    }
}

/*
 *	Author:      Samuel Steullet
 *	Date:
 */
package ch.epfl.javions.adsb;

import ch.epfl.javions.GeoPos;

class AircraftState implements AircraftStateSetter {
    private String addition = "";
    @Override
    public void setLastMessageTimeStampNs(long timeStampNs) {
        //System.out.println("time : " + timeStampNs);
    }

    @Override
    public void setCategory(int category) {
        addition += "category : " + category + "\n";
        System.out.println("category : " + category);
    }

    @Override
    public void setCallSign(CallSign callSign) {
        addition += "indicatif : CallSign[" + callSign + "]\n";
        System.out.println("indicatif : " + callSign);
    }

    @Override
    public void setPosition(GeoPos position) {
        addition += "position : " + position + "\n";
        System.out.println("position : " + position);
    }

    @Override
    public void setAltitude(double altitude) {
        addition += "altitude : " + altitude + "\n";
        System.out.println("altitude : " + altitude);
    }

    @Override
    public void setVelocity(double velocity) {
        addition += "vitesse : " + velocity + "\n";
        System.out.println("vitesse : " + velocity);
        //return velocity;
    }

    @Override
    public void setTrackOrHeading(double trackOrHeading) {
        addition += "direction : " + trackOrHeading + "\n";
        System.out.println("direction : " + trackOrHeading);
    }
    public String getAddition(){return addition;}
}
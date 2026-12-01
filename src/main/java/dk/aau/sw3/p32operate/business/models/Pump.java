package dk.aau.sw3.p32operate.business.models;

//A class that represents a pump actuator with a status, and can be started and stopped
public class Pump implements Actuator {
    //The current status of the pump (e.g. IDLE or ACTIVE)
    private Status status;

    //Constructor that creates a pump with the status IDLE
    public Pump() {
        this.status = Status.IDLE;
    }

    //Sets the status of the pump to ACTIVE
    @Override
    public void start() {
        status = Status.ACTIVE;
    }

    //Sets the status of the pump to IDLE
    @Override
    public void stop() {
        status = Status.IDLE;
    }

    //Returns the current status of the pump
    public Status getStatus() {return status;}
}

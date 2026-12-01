package dk.aau.sw3.p32operate.business.models;

import lombok.Getter;
import lombok.Setter;

//A class that represents a battery actuator with a status and a battery level, and can be started, stopped and charged
public class Battery implements Actuator {
    //The current status of the battery (e.g. IDLE, ACTIVE or BATTERYCHARGING)
    @Getter
    private Status status;
    //The current charge level of the battery
    @Setter @Getter
    private int batteryLevel;

    //Constructor that creates a battery with the status IDLE and a battery level of 0
    public Battery() {
        this.status = Status.IDLE;
        this.batteryLevel = 0;
    }

    //Sets the status of the battery to ACTIVE
    @Override
    public void start() {
        status = Status.ACTIVE;
    }

    //Sets the status of the battery to IDLE
    @Override
    public void stop() {
        status = Status.IDLE;
    }

    //Sets the status of the battery to BATTERYCHARGING to indicate that it is being charged
    public void startCharge() {
        status = Status.BATTERYCHARGING;
    }

    //Sets the status of the battery back to IDLE to indicate that charging has stopped
    public void stopCharge() {
        status = Status.IDLE;
    }

    //A small test method that creates a Battery, prints its initial battery level, sets the level to 37 and prints it again
    static void main() {
        Battery battery = new Battery();

        battery.getBatteryLevel();
        System.out.println(battery.batteryLevel);
        battery.setBatteryLevel(37);
        System.out.println(battery.batteryLevel);


    }

}

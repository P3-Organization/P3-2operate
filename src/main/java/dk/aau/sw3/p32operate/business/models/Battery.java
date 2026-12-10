package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
/*
CHANGE STATE IN SQL WHEN STATE IS CHANGES (ON THE ACTUATOR AND CREATE A NEW RECORD
 */
public class Battery extends Actuator {

    private double level;
    private double capacity;
    private List<BatteryRecord> batteryRecords;

    public Battery() {
        super(0, ActuatorState.IDLE, new ArrayList<>());
        this.level = 0;
        this.capacity = 100;
    }

    public Battery(int id, ActuatorState state, double level, double capacity, List<StateRecord> stateRecords) {
        super(id, state, stateRecords);
        this.level = level;
        this.capacity = capacity;
    }

    @Override
    public void start(){
        setState(ActuatorState.ACTIVE);
        System.out.println("STARTED USING BATTERY");
    }

    public void stop(){
        setState(ActuatorState.IDLE);
        System.out.println("STOPPED USING BATTERY");
    }

    public void startCharge() {
        setState(ActuatorState.BATTERY_CHARGING);
        System.out.println("CHARGING BATTERY");
    }

    public void stopCharge() {
        setState(ActuatorState.IDLE);
        System.out.println("STOPPED CHARGING BATTERY");
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Battery that = (Battery) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}

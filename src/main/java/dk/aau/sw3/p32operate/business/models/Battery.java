package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.interfaces.IActuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Battery implements IActuator {

    private ActuatorState state;
    private double batteryLevel;

    public Battery() {
        this.state = ActuatorState.IDLE;
        this.batteryLevel = 0;
    }

    @Override
    public void start() {
        state = ActuatorState.ACTIVE;
    }

    @Override
    public void stop() {
        state = ActuatorState.IDLE;
    }

    public void startCharge() {
        state = ActuatorState.BATTERY_CHARGING;
    }

    public void stopCharge() {
        state = ActuatorState.IDLE;
    }

    static void main() {
        Battery battery = new Battery();

        battery.getBatteryLevel();
        System.out.println(battery.batteryLevel);
        battery.setBatteryLevel(37);
        System.out.println(battery.batteryLevel);


    }

}

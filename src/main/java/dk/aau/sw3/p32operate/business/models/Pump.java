package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.interfaces.IActuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;

public class Pump implements IActuator {
    private ActuatorState state;

    public Pump() {
        this.state = ActuatorState.IDLE;
    }

    @Override
    public void start() {
        state = ActuatorState.ACTIVE;
    }

    @Override
    public void stop() {
        state = ActuatorState.IDLE;
    }

    public ActuatorState getStatus() {return state;}
}

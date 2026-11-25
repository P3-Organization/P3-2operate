package dk.aau.sw3.p32operate.business.models.interfaces;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;

public abstract class Actuator {

    public Actuator(ActuatorState state){
        this.state = state;
    }

    public ActuatorState getState() {
        return state;
    }

    public void setState(ActuatorState state) {
        this.state = state;
    }

    public void start() {

        setState(ActuatorState.ACTIVE);
    }

    public void stop() {
        setState(ActuatorState.IDLE);
    }

    ActuatorState state;
}

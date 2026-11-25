package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.interfaces.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

/*
CHANGE STATE IN SQL WHEN STATE IS CHANGES (ON THE ACTUATOR AND CREATE A NEW RECORD
 */
public class Pump extends Actuator {
    private ActuatorState state;

    public Pump() {
        super(ActuatorState.IDLE);
    }

    public Pump(ActuatorState actuatorState) {
        super(actuatorState);
    }

    @Override
    public void start(){
        setState(ActuatorState.ACTIVE);
        System.out.println("STARTED USING PUMP");
    }

    public void stop(){
        setState(ActuatorState.IDLE);
        System.out.println("STOPPED USING PUMP");
    }

    public ActuatorState getStatus() {return state;}
}

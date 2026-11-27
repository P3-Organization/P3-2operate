package dk.aau.sw3.p32operate.business.models.Abstract;

import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;

import java.util.List;

public abstract class Actuator {
    private int id;
    ActuatorState state;
    private List<StateRecord> stateRecords;

    public Actuator(){

    }
    public Actuator(int id, ActuatorState state, List<StateRecord> stateRecords)
    {
        this.id = id;
        this.state = state;
        this.stateRecords = stateRecords;
    }

    public ActuatorState getState() {return state;}

    public void setState(ActuatorState state) {
        this.state = state;
    }

    public int getId(){return id;}

    public void setId(int id){this.id = id;}

    public List<StateRecord> getStateRecords(){return stateRecords;}
    public void setStateRecords(List<StateRecord> stateRecords){this.stateRecords = stateRecords;}


    public void start() {

        setState(ActuatorState.ACTIVE);
    }

    public void stop() {
        setState(ActuatorState.IDLE);
    }

}

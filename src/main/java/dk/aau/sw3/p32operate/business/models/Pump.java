package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import lombok.Getter;
import lombok.Setter;

import java.lang.classfile.instruction.ReturnInstruction;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter

/*
CHANGE STATE IN SQL WHEN STATE IS CHANGES (ON THE ACTUATOR AND CREATE A NEW RECORD
 */
public class Pump extends Actuator {
    private ActuatorState state;
    private Room room;

    public Pump() {
        super(0, ActuatorState.IDLE, new ArrayList<>());
    }

    public Pump(int id, ActuatorState actuatorState, List<StateRecord> stateRecords, Room room) {
        super(id, actuatorState, stateRecords);
        this.room = room;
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Pump that = (Pump) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}

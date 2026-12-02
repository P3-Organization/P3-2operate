package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;

//Maps an actuator entity to an actuator model (pump or battery)
public interface IActuatorMapper {

    Actuator mapEntityToActuator(ActuatorEntity e);
    Actuator mapEntityToActuator(ActuatorEntity e, Room room);
    ActuatorEntity mapActuatorToEntity(Actuator e);
    ActuatorEntity mapActuatorToEntity(Actuator e, RoomEntity roomEntity);
}

package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;

import java.util.List;

//Maps an actuator entity to an actuator model (pump or battery)
public interface IActuatorMapper {

    Actuator mapEntityToActuator(ActuatorEntity e, Room room, List<StateRecordEntity> stateRecordEntities);
    Actuator mapEntityToActuator(ActuatorEntity e, List<BatteryRecordEntity> batteryRecordEntities, List<StateRecordEntity> stateRecordEntities);
    Actuator mapEntityToActuator(ActuatorEntity e, Room room, List<BatteryRecordEntity> batteryRecordEntities, List<StateRecordEntity> stateRecordEntities);
    ActuatorEntity mapActuatorToEntity(Actuator e);
    ActuatorEntity mapActuatorToEntity(Actuator e, RoomEntity roomEntity);
}

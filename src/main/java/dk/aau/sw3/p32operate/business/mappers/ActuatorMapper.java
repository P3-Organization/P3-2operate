package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActuatorMapper implements IActuatorMapper {

    IStateRecordMapper stateRecordMapper;

    public ActuatorMapper(IStateRecordMapper stateRecordMapper) {
        this.stateRecordMapper = stateRecordMapper;
    }

    @Override
    public Actuator mapEntityToActuator(ActuatorEntity actuatorEntity){
        return this.mapEntityToActuator(actuatorEntity, null);
    }

    @Override
    public Actuator mapEntityToActuator(ActuatorEntity actuatorEntity, Room room) {
        if(actuatorEntity.getType() == ActuatorType.BATTERY){
            Battery actuator = new Battery();
            actuator.setId(actuatorEntity.getId());
            actuator.setState(actuatorEntity.getState());
            actuator.setLevel(((BatteryEntity) actuatorEntity).getLevel());
            actuator.setCapacity(((BatteryEntity) actuatorEntity).getCapacity());
            List<StateRecord> stateRecords = stateRecordMapper.mapFromEntityListToStateRecordList(actuatorEntity.getStateRecords(), actuator);
            actuator.setStateRecords(stateRecords);
            return actuator;
        }else  if(actuatorEntity.getType()==ActuatorType.PUMP){
            Pump actuator = new Pump();
            actuator.setId(actuatorEntity.getId());
            actuator.setState(actuatorEntity.getState());
            actuator.setRoom(room);
            List<StateRecord> stateRecords = stateRecordMapper.mapFromEntityListToStateRecordList(actuatorEntity.getStateRecords(), actuator);
            actuator.setStateRecords(stateRecords);
            return actuator;
        }
        return null;
    }

    @Override
    public ActuatorEntity mapActuatorToEntity(Actuator e){
        return this.mapActuatorToEntity(e, null);
    }

    @Override
    public ActuatorEntity mapActuatorToEntity(Actuator e, RoomEntity roomEntity) {
        if(e instanceof Battery){
            BatteryEntity batteryEntity = new BatteryEntity();
            List<StateRecordEntity> stateRecordEntities = stateRecordMapper.mapFromStateRecordListToEntityList(e.getStateRecords(), batteryEntity);
            batteryEntity.setState(e.getState());
            batteryEntity.setType(ActuatorType.BATTERY);
            batteryEntity.setCapacity(((Battery) e).getCapacity());
            batteryEntity.setLevel(((Battery) e).getLevel());
            batteryEntity.setId(e.getId());
            batteryEntity.setStateRecords(stateRecordEntities);
            return batteryEntity;
        }else  if(e instanceof Pump){
            PumpEntity pumpEntity = new PumpEntity();
            List<StateRecordEntity> stateRecordEntities = stateRecordMapper.mapFromStateRecordListToEntityList(e.getStateRecords(), pumpEntity);
            pumpEntity.setRoom(roomEntity);
            pumpEntity.setType(ActuatorType.PUMP);
            pumpEntity.setState(e.getState());
            pumpEntity.setId(e.getId());
            pumpEntity.setStateRecords(stateRecordEntities);
            return pumpEntity;
        }
        return null;
    }
}

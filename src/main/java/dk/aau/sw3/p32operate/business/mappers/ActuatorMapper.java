package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IBatteryRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.*;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ActuatorMapper implements IActuatorMapper {

    IStateRecordMapper stateRecordMapper;
    IBatteryRecordMapper batteryRecordMapper;

    public ActuatorMapper(IStateRecordMapper stateRecordMapper, IBatteryRecordMapper batteryRecordMapper) {
        this.stateRecordMapper = stateRecordMapper;
        this.batteryRecordMapper = batteryRecordMapper;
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
            List<StateRecord> stateRecords = stateRecordMapper.mapFromEntityListToStateRecordList(actuatorEntity.getStateRecords(), actuator);
            List<BatteryRecord> batteryRecords = batteryRecordMapper.mapFromMultipleEntitiesToBatteryRecords((((BatteryEntity) actuatorEntity).getBatteryRecordEntities()), actuator );
            if(batteryRecords.size() > 0){
                actuator.setLevel(((BatteryEntity) actuatorEntity).getBatteryRecordEntities().getFirst().getLevel());
            }else {
                actuator.setLevel(0);
            }
            actuator.setCapacity(((BatteryEntity) actuatorEntity).getCapacity());
            actuator.setBatteryRecords(batteryRecords);
            actuator.setStateRecords(stateRecords);
            actuator.setActuatorType(ActuatorType.BATTERY);
            return actuator;
        }else  if(actuatorEntity.getType()==ActuatorType.PUMP){
            Pump actuator = new Pump();
            actuator.setId(actuatorEntity.getId());
            actuator.setState(actuatorEntity.getState());
            actuator.setRoom(room);
            List<StateRecord> stateRecords = stateRecordMapper.mapFromEntityListToStateRecordList(actuatorEntity.getStateRecords(), actuator);
            actuator.setStateRecords(stateRecords);
            actuator.setActuatorType(ActuatorType.PUMP);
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
        if(e.getActuatorType() == ActuatorType.BATTERY){
            BatteryEntity batteryEntity = new BatteryEntity();
            List<StateRecordEntity> stateRecordEntities = stateRecordMapper.mapFromStateRecordListToEntityList(e.getStateRecords(), batteryEntity);
            List<BatteryRecordEntity> batteryRecordEntities = batteryRecordMapper.mapFromMultipleBatteryRecordsToEntities(((Battery) e).getBatteryRecords(), batteryEntity);
            batteryEntity.setBatteryRecordEntities(batteryRecordEntities);
            batteryEntity.setState(e.getState());
            batteryEntity.setType(ActuatorType.BATTERY);
            batteryEntity.setCapacity(((Battery) e).getCapacity());
            batteryEntity.setId(e.getId());
            batteryEntity.setStateRecords(stateRecordEntities);
            return batteryEntity;
        }else  if(e.getActuatorType() == ActuatorType.PUMP){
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

package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StateRecordMapper implements IStateRecordMapper {

    @Override
    public StateRecord mapFromEntityToStateRecord(StateRecordEntity stateRecordEntity, Actuator actuator) {
        return new StateRecord(
                stateRecordEntity.getId(),
                actuator,
                stateRecordEntity.getPreviousState(),
                stateRecordEntity.getTime(),
                stateRecordEntity.getNewState()
        );
    }

    @Override
    public List<StateRecord> mapFromEntityListToStateRecordList(List<StateRecordEntity> stateRecordEntities, Actuator actuator) {
        List<StateRecord> stateRecords = new ArrayList<>();
        if (stateRecordEntities == null){
            return null;
        }

        for (StateRecordEntity e : stateRecordEntities){
            stateRecords.add(this.mapFromEntityToStateRecord(e, actuator));

        }

        return stateRecords;
    }

    @Override
    public StateRecordEntity mapFromStateRecordToEntity(StateRecord stateRecord, ActuatorEntity actuatorEntity) {
        return new StateRecordEntity(
                stateRecord.getId(),
                actuatorEntity,
                stateRecord.getPreviousState(),
                stateRecord.getTime(),
                stateRecord.getNewState()
        );
    }

    @Override
    public List<StateRecordEntity> mapFromStateRecordListToEntityList(List<StateRecord> stateRecordList, ActuatorEntity actuatorEntity) {
        if (stateRecordList == null){
            return null;
        }
        List<StateRecordEntity> stateRecordEntities = new ArrayList<>();

        for (StateRecord e : stateRecordList){
            stateRecordEntities.add(this.mapFromStateRecordToEntity(e, actuatorEntity));

        }

        return stateRecordEntities;
    }
}

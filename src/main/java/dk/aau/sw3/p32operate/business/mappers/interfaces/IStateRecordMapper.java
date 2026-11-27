package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;

import java.util.List;

//Maps a state record entity into model
public interface IStateRecordMapper {
    StateRecord mapFromEntityToStateRecord(StateRecordEntity e, Actuator a);

    List<StateRecord> mapFromEntityListToStateRecordList(List<StateRecordEntity> le, Actuator a);

    StateRecordEntity mapFromStateRecordToEntity(StateRecord e, ActuatorEntity a);
    List<StateRecordEntity> mapFromStateRecordListToEntityList(List<StateRecord> le, ActuatorEntity a);
}

package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@ExtendWith(SpringExtension.class)
public class StateRecordMapperTests {
    @Autowired
    IStateRecordMapper stateRecordMapper;
    @Autowired
    IActuatorMapper actuatorMapper;

    @Test
    public void testThatASingleStateRecordIsMappedCorrectly(){
        BatteryEntity actuatorEntity = new BatteryEntity();
        actuatorEntity.setState(ActuatorState.IDLE);
        actuatorEntity.setId(1);
        actuatorEntity.setType(ActuatorType.BATTERY);
        actuatorEntity.setStateRecords(new ArrayList<>());
        actuatorEntity.setCapacity(100);

        StateRecordEntity recordEntity = new StateRecordEntity();
        recordEntity.setActuator(actuatorEntity);
        recordEntity.setId(1);
        recordEntity.setPreviousState(ActuatorState.IDLE);
        recordEntity.setNewState(ActuatorState.BATTERY_CHARGING);
        recordEntity.setTime(LocalDateTime.now());

        Actuator actuator = actuatorMapper.mapEntityToActuator(actuatorEntity);

        StateRecord stateRecord = stateRecordMapper.mapFromEntityToStateRecord(recordEntity,actuator);
        assertThat(stateRecord.getActuator()).isEqualTo(actuator);
        assertThat(stateRecord.getId()).isEqualTo(recordEntity.getId());
        assertThat(stateRecord.getNewState()).isEqualTo(recordEntity.getNewState());
        assertThat(stateRecord.getPreviousState()).isEqualTo(recordEntity.getPreviousState());
        assertThat(stateRecord.getTime()).isEqualTo(recordEntity.getTime());
    }

    @Test
    public void testThatMultipleRecordIsMappedCorrectly(){
        BatteryEntity actuatorEntity = new BatteryEntity();
        actuatorEntity.setState(ActuatorState.IDLE);
        actuatorEntity.setId(1);
        actuatorEntity.setType(ActuatorType.BATTERY);
        actuatorEntity.setStateRecords(new ArrayList<>());
        actuatorEntity.setCapacity(100);

        StateRecordEntity recordEntity1 = new StateRecordEntity();
        recordEntity1.setActuator(actuatorEntity);
        recordEntity1.setId(1);
        recordEntity1.setPreviousState(ActuatorState.IDLE);
        recordEntity1.setNewState(ActuatorState.BATTERY_CHARGING);
        recordEntity1.setTime(LocalDateTime.now());

        StateRecordEntity recordEntity2 = new StateRecordEntity();
        recordEntity2.setActuator(actuatorEntity);
        recordEntity2.setId(2);
        recordEntity2.setPreviousState(ActuatorState.IDLE);
        recordEntity2.setNewState(ActuatorState.ACTIVE);
        recordEntity2.setTime(LocalDateTime.now());

        Actuator actuator = actuatorMapper.mapEntityToActuator(actuatorEntity);

        StateRecord stateRecord1 = stateRecordMapper.mapFromEntityToStateRecord(recordEntity1,actuator);
        StateRecord stateRecord2 = stateRecordMapper.mapFromEntityToStateRecord(recordEntity2,actuator);

        List<StateRecordEntity> stateRecordList = new ArrayList<>();
        stateRecordList.add(recordEntity1);
        stateRecordList.add(recordEntity2);

        List<StateRecord> stateRecords = stateRecordMapper.mapFromEntityListToStateRecordList(stateRecordList, actuator);
        assertThat(stateRecords).hasSize(2);
        assertThat(stateRecords).contains(stateRecord1,stateRecord2);
    }

    @Test
    public void testThatMultipleStateRecordsCanBeMappedToEntities(){
        Battery actuator = new Battery();
        actuator.setState(ActuatorState.IDLE);
        actuator.setId(1);
        actuator.setLevel(100);
        actuator.setCapacity(102);

        StateRecord stateRecord1 = new StateRecord();
        stateRecord1.setActuator(actuator);
        stateRecord1.setId(1);
        stateRecord1.setPreviousState(ActuatorState.IDLE);
        stateRecord1.setNewState(ActuatorState.BATTERY_CHARGING);
        stateRecord1.setTime(LocalDateTime.now());

        StateRecord stateRecord2 = new StateRecord();
        stateRecord2.setActuator(actuator);
        stateRecord2.setId(2);
        stateRecord2.setPreviousState(ActuatorState.IDLE);
        stateRecord2.setNewState(ActuatorState.BATTERY_CHARGING);
        stateRecord2.setTime(LocalDateTime.now());

        ActuatorEntity actuatorEntity = actuatorMapper.mapActuatorToEntity(actuator);

        StateRecordEntity stateRecordEntity1 = stateRecordMapper.mapFromStateRecordToEntity (stateRecord1,actuatorEntity);
        StateRecordEntity stateRecordEntity12 = stateRecordMapper.mapFromStateRecordToEntity(stateRecord2,actuatorEntity);

        List<StateRecord> stateRecordList = new ArrayList<>();
        stateRecordList.add(stateRecord1);
        stateRecordList.add(stateRecord2);

        List<StateRecordEntity> stateRecords = stateRecordMapper.mapFromStateRecordListToEntityList(stateRecordList, actuatorEntity);
        assertThat(stateRecords).hasSize(2);
        assertThat(stateRecords).contains(stateRecordEntity1,stateRecordEntity1);
    }

    @Test
    void testThatStateRecordCanBeMappedToEntity(){
        Battery actuator = new Battery();
        actuator.setState(ActuatorState.IDLE);
        actuator.setId(1);
        actuator.setLevel(100);
        actuator.setCapacity(102);


        StateRecord stateRecord1 = new StateRecord();
        stateRecord1.setActuator(actuator);
        stateRecord1.setId(1);
        stateRecord1.setPreviousState(ActuatorState.IDLE);
        stateRecord1.setNewState(ActuatorState.BATTERY_CHARGING);
        stateRecord1.setTime(LocalDateTime.now());

        ActuatorEntity actuatorEntity = actuatorMapper.mapActuatorToEntity(actuator);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord1, actuatorEntity);
        assertThat(stateRecord1.getTime()).isEqualTo(stateRecordEntity.getTime());
        assertThat(stateRecord1.getPreviousState()).isEqualTo(stateRecordEntity.getPreviousState());
        assertThat(stateRecord1.getNewState()).isEqualTo(stateRecordEntity.getNewState());
        assertThat(stateRecord1.getId()).isEqualTo(stateRecordEntity.getId());
    }

}

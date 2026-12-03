package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IBatteryRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class ActuatorMapTests {
    @Autowired
    IActuatorMapper actuatorMapper;
    @Autowired
    IStateRecordMapper stateRecordMapper;
    @Autowired
    IBatteryRecordMapper batteryRecordMapper;

    @Test
    void testThatBatteryEntityIsMappedCorrectly(){
        BatteryEntity batteryEntity = new BatteryEntity();
        batteryEntity.setCapacity(176.4);
        batteryEntity.setId(1);
        batteryEntity.setState(ActuatorState.ACTIVE);
        batteryEntity.setType(ActuatorType.BATTERY);

        BatteryRecordEntity batteryRecordEntity1 = new BatteryRecordEntity();
        batteryRecordEntity1.setLevel(20);
        batteryRecordEntity1.setBattery(new BatteryEntity());
        batteryRecordEntity1.setId(1);
        batteryRecordEntity1.setTime(LocalDateTime.now());

        BatteryRecordEntity batteryRecordEntity2 = new BatteryRecordEntity();
        batteryRecordEntity2.setLevel(30);
        batteryRecordEntity2.setBattery(new BatteryEntity());
        batteryRecordEntity2.setId(2);
        batteryRecordEntity2.setTime(LocalDateTime.of(2024,12,12,0,0,0));

        List<BatteryRecordEntity> batteryRecordEntities = new ArrayList<>();
        batteryRecordEntities.add(batteryRecordEntity1);
        batteryRecordEntities.add(batteryRecordEntity2);

        StateRecordEntity stateRecordEntity1 = new StateRecordEntity();
        stateRecordEntity1.setId(1);
        stateRecordEntity1.setActuator(batteryEntity);
        stateRecordEntity1.setPreviousState(ActuatorState.IDLE);
        stateRecordEntity1.setNewState(ActuatorState.ACTIVE);

        StateRecordEntity stateRecordEntity2 = new StateRecordEntity();
        stateRecordEntity2.setId(2);
        stateRecordEntity2.setActuator(batteryEntity);
        stateRecordEntity2.setPreviousState(ActuatorState.ACTIVE);
        stateRecordEntity2.setNewState(ActuatorState.IDLE);

        List<StateRecordEntity> stateRecordEntities = new ArrayList<>();
        stateRecordEntities.add(stateRecordEntity1);
        stateRecordEntities.add(stateRecordEntity2);

        Battery battery = (Battery) actuatorMapper.mapEntityToActuator(batteryEntity, batteryRecordEntities, stateRecordEntities);

        BatteryRecord batteryRecord1 = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity1, battery);
        BatteryRecord batteryRecord2 = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity2, battery);
        StateRecord stateRecord1 = stateRecordMapper.mapFromEntityToStateRecord(stateRecordEntity1, battery);
        StateRecord stateRecord2 = stateRecordMapper.mapFromEntityToStateRecord(stateRecordEntity2, battery);

        assertThat(battery.getCapacity()).isEqualTo(batteryEntity.getCapacity());
        assertThat(battery.getState()).isEqualTo(batteryEntity.getState());
        assertThat(battery.getActuatorType()).isEqualTo(batteryEntity.getType());
        assertThat(battery.getBatteryRecords()).hasSize(2);
        assertThat(battery.getBatteryRecords()).contains(batteryRecord1, batteryRecord2);
        assertThat(battery.getLevel()).isEqualTo(batteryRecord1.getLevel());

        assertThat(battery.getStateRecords()).hasSize(2);
        assertThat(battery.getStateRecords()).contains(stateRecord1, stateRecord2);
    }

    @Test
    void testThatBatteryIsMappedCorrectlyToEntity(){
        Battery battery = new Battery();
        battery.setLevel(30.3);
        battery.setCapacity(100);
        battery.setState(ActuatorState.IDLE);
        battery.setActuatorType(ActuatorType.BATTERY);

        StateRecord stateRecord = new StateRecord();
        stateRecord.setActuator(battery);
        stateRecord.setId(1);
        stateRecord.setNewState(ActuatorState.ACTIVE);
        stateRecord.setPreviousState(ActuatorState.IDLE);
        stateRecord.setTime(LocalDateTime.now());

        BatteryRecord batteryRecord1 = new BatteryRecord();
        batteryRecord1.setBattery(new Battery());
        batteryRecord1.setLevel(20.0);
        batteryRecord1.setId(1);
        batteryRecord1.setTime(LocalDateTime.now());

        BatteryRecord batteryRecord2 = new BatteryRecord();
        batteryRecord2.setBattery(new Battery());
        batteryRecord2.setId(1);
        batteryRecord2.setLevel(43.2);
        batteryRecord2.setTime(LocalDateTime.now());

        List<BatteryRecord> batteryRecords = new ArrayList<>();
        batteryRecords.add(batteryRecord1);
        batteryRecords.add(batteryRecord2);
        battery.setBatteryRecords(batteryRecords);

        List<StateRecord> stateRecordList = new ArrayList<>();
        stateRecordList.add(stateRecord);
        battery.setStateRecords(stateRecordList);

        BatteryEntity batteryEntity = (BatteryEntity) actuatorMapper.mapActuatorToEntity(battery);

        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, batteryEntity);
        BatteryRecordEntity batteryRecordEntity1 = batteryRecordMapper.mapFromBatteryRecordToEntity(batteryRecord1, batteryEntity);
        BatteryRecordEntity batteryRecordEntity2 = batteryRecordMapper.mapFromBatteryRecordToEntity(batteryRecord2, batteryEntity);

        assertThat(battery.getCapacity()).isEqualTo(batteryEntity.getCapacity());
        assertThat(battery.getState()).isEqualTo(batteryEntity.getState());
    }
}

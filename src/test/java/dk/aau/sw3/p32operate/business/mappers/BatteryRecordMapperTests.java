package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IBatteryRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IBatteryRecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class BatteryRecordMapperTests {
    @Autowired
    IBatteryRecordMapper batteryRecordMapper;

    @Test
    void testThatSingleBatteryRecordEntityIsMappedCorrect(){
        Battery battery = new Battery();
        battery.setActuatorType(ActuatorType.BATTERY);
        battery.setCapacity(100);
        battery.setLevel(24);
        battery.setStateRecords(new ArrayList<>());
        battery.setState(ActuatorState.IDLE);
        battery.setId(1);

        BatteryRecordEntity batteryRecordEntity = new BatteryRecordEntity();
        batteryRecordEntity.setLevel(20);
        batteryRecordEntity.setBattery(new BatteryEntity());
        batteryRecordEntity.setId(1);
        batteryRecordEntity.setTime(LocalDateTime.now());

        BatteryRecord batteryRecord = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity, battery);
        assertThat(batteryRecord.getBattery()).isEqualTo(battery);
        assertThat(batteryRecord.getId()).isEqualTo(batteryRecordEntity.getId());
        assertThat(batteryRecord.getLevel()).isEqualTo(batteryRecordEntity.getLevel());
        assertThat(batteryRecord.getTime()).isEqualTo(batteryRecordEntity.getTime());
    }

    @Test
    void testThatMultipleBatteryRecordEntityIsMappedCorrect(){
        Battery battery = new Battery();
        battery.setActuatorType(ActuatorType.BATTERY);
        battery.setCapacity(100);
        battery.setLevel(24);
        battery.setStateRecords(new ArrayList<>());
        battery.setState(ActuatorState.IDLE);
        battery.setId(1);

        BatteryRecordEntity batteryRecordEntity1 = new BatteryRecordEntity();
        batteryRecordEntity1.setLevel(20);
        batteryRecordEntity1.setBattery(new BatteryEntity());
        batteryRecordEntity1.setId(1);
        batteryRecordEntity1.setTime(LocalDateTime.now());

        BatteryRecordEntity batteryRecordEntity2 = new BatteryRecordEntity();
        batteryRecordEntity2.setLevel(30);
        batteryRecordEntity2.setBattery(new BatteryEntity());
        batteryRecordEntity2.setId(2);
        batteryRecordEntity2.setTime(LocalDateTime.now());

        List<BatteryRecordEntity> batteryRecordEntities = new ArrayList<>();
        batteryRecordEntities.add(batteryRecordEntity1);
        batteryRecordEntities.add(batteryRecordEntity2);

        BatteryRecord batteryRecord1 = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity1, battery);
        BatteryRecord batteryRecord2 = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity2, battery);

        List<BatteryRecord> batteryRecords = batteryRecordMapper.mapFromMultipleEntitiesToBatteryRecords(batteryRecordEntities, battery);
        assertThat(batteryRecords).hasSize(2);
        assertThat(batteryRecords).contains(batteryRecord1, batteryRecord2);
    }

    @Test
    void testThatSingleBatteryRecordIsMappedCorrectToEntity(){
        BatteryEntity batteryEntity = new BatteryEntity();
        batteryEntity.setType(ActuatorType.BATTERY);
        batteryEntity.setCapacity(100);
        batteryEntity.setStateRecords(new ArrayList<>());
        batteryEntity.setState(ActuatorState.IDLE);
        batteryEntity.setId(1);

        BatteryRecord batteryRecord = new BatteryRecord();
        batteryRecord.setBattery(new Battery());
        batteryRecord.setId(1);
        batteryRecord.setLevel(40.4);
        batteryRecord.setTime(LocalDateTime.now());


        BatteryRecordEntity batteryRecordEntity = batteryRecordMapper.mapFromBatteryRecordToEntity(batteryRecord, batteryEntity);
        assertThat(batteryRecordEntity.getBattery()).isEqualTo(batteryEntity);
        assertThat(batteryRecord.getId()).isEqualTo(batteryRecordEntity.getId());
        assertThat(batteryRecord.getLevel()).isEqualTo(batteryRecordEntity.getLevel());
        assertThat(batteryRecord.getTime()).isEqualTo(batteryRecordEntity.getTime());
    }

    @Test
    void testThatMultipleBatteryRecordEntityEntitiesIsMappedCorrect(){
        BatteryEntity batteryEntity = new BatteryEntity();
        batteryEntity.setType(ActuatorType.BATTERY);
        batteryEntity.setCapacity(100);
        batteryEntity.setStateRecords(new ArrayList<>());
        batteryEntity.setState(ActuatorState.IDLE);
        batteryEntity.setId(1);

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

        BatteryRecordEntity batteryRecordEntity1 = batteryRecordMapper.mapFromBatteryRecordToEntity(batteryRecord1, batteryEntity);
        BatteryRecordEntity batteryRecordEntity2 = batteryRecordMapper.mapFromBatteryRecordToEntity(batteryRecord2, batteryEntity);

        List<BatteryRecordEntity> batteryRecordEntities = batteryRecordMapper.mapFromMultipleBatteryRecordsToEntities(batteryRecords, batteryEntity);
        assertThat(batteryRecordEntities).hasSize(2);
        assertThat(batteryRecordEntities).contains(batteryRecordEntity1, batteryRecordEntity1);
    }
}

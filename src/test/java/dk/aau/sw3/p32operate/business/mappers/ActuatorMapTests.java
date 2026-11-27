package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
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

    @Test
    void testThatBatteryEntityIsMappedCorrectly(){
        BatteryEntity batteryEntity = new BatteryEntity();
        batteryEntity.setLevel(40.5);
        batteryEntity.setCapacity(176.4);
        batteryEntity.setId(1);
        batteryEntity.setState(ActuatorState.ACTIVE);
        batteryEntity.setType(ActuatorType.BATTERY);

        Battery battery = (Battery) actuatorMapper.mapEntityToActuator(batteryEntity);
        assertThat(battery.getLevel()).isEqualTo(batteryEntity.getLevel());
        assertThat(battery.getCapacity()).isEqualTo(batteryEntity.getCapacity());
        assertThat(battery.getState()).isEqualTo(batteryEntity.getState());
    }

    @Test
    void testThatBatteryIsMappedCorrectlyToEntity(){
        Battery battery = new Battery();
        battery.setLevel(30.3);
        battery.setCapacity(100);
        battery.setState(ActuatorState.IDLE);

        StateRecord stateRecord = new StateRecord();
        stateRecord.setActuator(battery);
        stateRecord.setId(1);
        stateRecord.setNewState(ActuatorState.ACTIVE);
        stateRecord.setPreviousState(ActuatorState.IDLE);
        stateRecord.setTime(LocalDateTime.now());

        List<StateRecord> stateRecordList = new ArrayList<>();
        stateRecordList.add(stateRecord);
        battery.setStateRecords(stateRecordList);
        BatteryEntity batteryEntity = (BatteryEntity) actuatorMapper.mapActuatorToEntity(battery);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, batteryEntity);

        assertThat(battery.getLevel()).isEqualTo(batteryEntity.getLevel());
        assertThat(battery.getCapacity()).isEqualTo(batteryEntity.getCapacity());
        assertThat(battery.getState()).isEqualTo(batteryEntity.getState());
        assertThat(batteryEntity.getStateRecords()).hasSize(1);
        assertThat(batteryEntity.getStateRecords()).contains(stateRecordEntity);

    }
}

package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

@SpringBootTest
public class ActuatorMapTests {
    @Autowired
    IActuatorMapper actuatorMapper;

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
}

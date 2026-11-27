package dk.aau.sw3.p32operate.business.servives;

import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class BatteryServiceTests {
    @Autowired
    IBatteryService batteryService;

    @Autowired
    IActuatorRepository actuatorRepository;
    @Autowired
    TestEntityManager entityManager;

    private BatteryEntity batteryEntity1;
    private BatteryEntity batteryEntity2;

    @BeforeEach
    void setUp(){
        batteryEntity1 = new BatteryEntity();
        batteryEntity1.setLevel(40);
        batteryEntity1.setCapacity(100);
        batteryEntity1.setType(ActuatorType.BATTERY);
        batteryEntity1.setState(ActuatorState.IDLE);
        actuatorRepository.save(batteryEntity1);

        batteryEntity2 = new BatteryEntity();
        batteryEntity2.setLevel(40);
        batteryEntity2.setCapacity(100);
        batteryEntity2.setType(ActuatorType.BATTERY);
        batteryEntity2.setState(ActuatorState.ACTIVE);
        actuatorRepository.save(batteryEntity2);

    }

//    @Test
//    void testThatTheStateIsChangedInTheDatabaseAfterStart(){
//        batteryService.start(batteryEntity1.getId());
//        BatteryEntity batteryEntity1 = (BatteryEntity) actuatorRepository.findById(bat .getId()).get();
//        assertThat(batteryEntity1.getState()).isEqualTo(ActuatorState.ACTIVE);
//    }
//
//    @Test
//    void testThatTheStateIsChangedInTheDatabaseAfterStop(){
//        batteryService.stop(batteryEntity2.getId());
//        BatteryEntity batteryEntity1 = (BatteryEntity) actuatorRepository.findById(batteryEntity2.getId()).get();
//        assertThat(batteryEntity1.getState()).isEqualTo(ActuatorState.IDLE);
//    }
}

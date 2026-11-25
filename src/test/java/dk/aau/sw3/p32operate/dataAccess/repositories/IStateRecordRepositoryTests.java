package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 TEST THAT WHEN STATE IS CHANGED THAT A NEW ONE OCCOURS IN THE RECORDS!
 */

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class IStateRecordRepositoryTests {
    @Autowired
    private IStateRecordRepository stateRecordRepository;
    @Autowired
    private IActuatorRepository actuatorRepository;
    @Autowired
    private TestEntityManager entityManager;

    BatteryEntity actuator1;
    StateRecordEntity record1;
    StateRecordEntity record2;

    @BeforeEach
    void setUp(){
        actuator1 = new BatteryEntity();
        actuator1.setState(ActuatorState.IDLE);
        actuator1.setType(ActuatorType.BATTERY);
        actuator1.setCapacity(100);
        actuator1.setLevel(0);
        actuatorRepository.save(actuator1);

        record1 = new StateRecordEntity();
        record1.setActuator(actuator1);
        record1.setNewState(ActuatorState.BATTERY_CHARGING);
        record1.setPreviousState(ActuatorState.IDLE);
        record1.setTime(LocalDateTime.of(2024,11,11,0,0,0));
        stateRecordRepository.save(record1);

        record2 = new StateRecordEntity();
        record2.setActuator(actuator1);
        record2.setNewState(ActuatorState.IDLE);
        record2.setPreviousState(ActuatorState.BATTERY_CHARGING);
        stateRecordRepository.save(record2);
    }

    @Test
    void testThatSavedRecordsCanBeFound(){
        Optional<StateRecordEntity> stateRecordEntity = stateRecordRepository.findById(record1.getId());
        assertThat(stateRecordEntity).isPresent();
        assertThat(stateRecordEntity.get().getActuator()).isEqualTo(actuator1);
        assertThat(stateRecordEntity.get().getId()).isEqualTo(record1.getId());
        assertThat(stateRecordEntity.get().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntity.get().getNewState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(stateRecordEntity.get().getTime()).isEqualTo(record1.getTime());
    }

    @Test
    void testThatSavedRecordsCanBeFoundByActuator(){
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> actuator = actuatorRepository.findById(actuator1.getId());
        assertThat(actuator).isPresent();
        List<StateRecordEntity> stateRecordEntities = actuator.get().getStateRecords();
        assertThat(stateRecordEntities).hasSize(2);
        assertThat(stateRecordEntities).contains(record1, record2);
        assertThat(stateRecordEntities.getFirst()).isEqualTo(record2);
    }
}

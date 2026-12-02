package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class IBatteryRecordRepositoryTests {
    @Autowired
    IBatteryRecordRepository batteryRecordRepository;
    @Autowired
    IActuatorRepository actuatorRepository;
    @Autowired
    private TestEntityManager entityManager;

    BatteryEntity batteryEntity;
    BatteryRecordEntity batteryRecord1;
    BatteryRecordEntity batteryRecord2;
    @BeforeEach
    public void setUp(){
        batteryEntity = new BatteryEntity();
        batteryEntity.setCapacity(100);
        batteryEntity.setState(ActuatorState.IDLE);
        batteryEntity.setType(ActuatorType.BATTERY);
        actuatorRepository.save(batteryEntity);

        batteryRecord1 = new BatteryRecordEntity();
        batteryRecord1.setBattery(batteryEntity);
        batteryRecord1.setLevel(20);
        batteryRecordRepository.save(batteryRecord1);

        batteryRecord2 = new BatteryRecordEntity();
        batteryRecord2.setBattery(batteryEntity);
        batteryRecord2.setLevel(40);
        batteryRecordRepository.save(batteryRecord2);
    }

    @Test
    void testThatASingleBatteryRecordCanBeFound(){
        Optional<BatteryRecordEntity> batteryRecordEntity = batteryRecordRepository.findById(batteryRecord1.getId());
        assertThat(batteryRecordEntity).isPresent();
        assertThat(batteryRecordEntity.get()).isEqualTo(batteryRecord1);
    }

    @Test
    void testThatAllBatteryRecordsCanBeFound(){
        List<BatteryRecordEntity> batteryRecordEntity = batteryRecordRepository.findByBatteryId(batteryEntity.getId());
        assertThat(batteryRecordEntity).hasSize(2);
        assertThat(batteryRecordEntity).contains(batteryRecord1, batteryRecord2);
    }

    @Test
    void testThatBatteryRecordsCanBeFoundOnBattery(){
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> actuatorEntity = actuatorRepository.findById(batteryEntity.getId());
        assertThat(actuatorEntity).isPresent();
        BatteryEntity newBatteryEntity = (BatteryEntity) actuatorEntity.get();
        assertThat(newBatteryEntity.getBatteryRecordEntities()).hasSize(2);
        assertThat(newBatteryEntity.getBatteryRecordEntities()).contains(batteryRecord1, batteryRecord2);
    }
}

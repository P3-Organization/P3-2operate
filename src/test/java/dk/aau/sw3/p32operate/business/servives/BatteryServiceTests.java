package dk.aau.sw3.p32operate.business.servives;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.mappers.ActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.BatteryRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.StateRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.business.services.BatteryService;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@Import({BatteryService.class, ActuatorMapper.class, StateRecordMapper.class, BatteryRecordMapper.class})
public class BatteryServiceTests {
    @Autowired
    IBatteryService batteryService;
    @Autowired
    IActuatorRepository actuatorRepository;
    @Autowired
    TestEntityManager entityManager;
    @Autowired
    IRoomRepository roomRepository;
    @Autowired
    IActuatorMapper actuatorMapper;

    private BatteryEntity batteryEntity1;
    private BatteryEntity batteryEntity2;
    private PumpEntity pumpEntity;
    private RoomEntity roomEntity;

    @BeforeEach
    void setUp(){
        batteryEntity1 = new BatteryEntity();
        batteryEntity1.setCapacity(100);
        batteryEntity1.setType(ActuatorType.BATTERY);
        batteryEntity1.setState(ActuatorState.IDLE);
        actuatorRepository.save(batteryEntity1);

        batteryEntity2 = new BatteryEntity();
        batteryEntity2.setCapacity(100);
        batteryEntity2.setType(ActuatorType.BATTERY);
        batteryEntity2.setState(ActuatorState.ACTIVE);
        actuatorRepository.save(batteryEntity2);

        roomEntity = new RoomEntity();
        roomEntity.setRoomRecordings(new ArrayList<>());
        roomEntity.setRoomName("Test");
        roomEntity.setRoomId(1);
        roomEntity.setPump(pumpEntity);
        roomRepository.save(roomEntity);

        pumpEntity = new PumpEntity();
        pumpEntity.setStateRecords(new ArrayList<>());
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);
        pumpEntity.setRoom(roomEntity);
        actuatorRepository.save(pumpEntity);

    }

    @Test
    void testThatTheBatteryStateIsChangedInTheDatabaseAfterStart(){
        batteryService.start(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(1);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInBatteryStart(){
        assertThatThrownBy(()->batteryService.start(batteryEntity2.getId())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalTypeInBatteryStart(){
        assertThatThrownBy(()->batteryService.start(pumpEntity.getId())).isInstanceOf(InvalidActuatorTypeException.class);
    }

    @Test
    void testThatTheBatteryStateIsChangedInTheDatabaseAfterStop(){
        batteryService.start(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(1);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
        batteryService.stop(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(2);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInBatteryStop(){
        assertThatThrownBy(()->batteryService.stop(batteryEntity1.getId())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalTypeInBatteryStop(){
        assertThatThrownBy(()->batteryService.stop(pumpEntity.getId())).isInstanceOf(InvalidActuatorTypeException.class);
    }

    @Test
    void testThatTheStateIsChangedInTheDatabaseAfterStartCharge(){
        batteryService.startCharging(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(1);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInStartCharge(){
        assertThatThrownBy(()->batteryService.startCharging(batteryEntity2.getId())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalTypeInStartCharge(){
        assertThatThrownBy(()->batteryService.startCharging(pumpEntity.getId())).isInstanceOf(InvalidActuatorTypeException.class);
    }

    @Test
    void testThatTheStateIsChangedInTheDatabaseAfterStopCharging(){
        batteryService.startCharging(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(1);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
        batteryService.stopCharging(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newBatteryEntity.get().getStateRecords()).hasSize(2);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(newBatteryEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInStopCharging(){
        assertThatThrownBy(()->batteryService.stopCharging(batteryEntity2.getId())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalTypeInStopCharging(){
        assertThatThrownBy(()->batteryService.stopCharging(pumpEntity.getId())).isInstanceOf(InvalidActuatorTypeException.class);
    }

    @Test
    void testThatBatteryCanBeFound(){
        Battery battery = batteryService.getBattery(batteryEntity1.getId());
        Battery batteryFound = (Battery) actuatorMapper.mapEntityToActuator(batteryEntity1);
        assertThat(battery).isEqualTo(batteryFound);
    }

    @Test
    void testThatNonExistingBatteryThrowsCorrectException(){
        assertThatThrownBy(()->batteryService.getBattery(40)).isInstanceOf(ActuatorNotFoundException.class);
    }
}

package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.mappers.ActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.BatteryRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.StateRecordMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IBatteryRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.*;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IBatteryRecordRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IStateRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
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
    @Autowired
    IBatteryRecordRepository batteryRecordRepository;
    @Autowired
    IBatteryRecordMapper batteryRecordMapper;
    @Autowired
    IStateRecordRepository stateRecordRepository;

    @MockitoBean(name = "actuatorApi", answers = Answers.RETURNS_DEEP_STUBS)
    private RestClient actuatorClient;

    private BatteryEntity batteryEntity1;
    private BatteryEntity batteryEntity2;
    private PumpEntity pumpEntity;
    private RoomEntity roomEntity;
    private BatteryRecordEntity batteryRecordEntity1;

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

        batteryRecordEntity1 = new BatteryRecordEntity();
        batteryRecordEntity1.setLevel(3.1);
        batteryRecordEntity1.setBattery(batteryEntity1);
        batteryRecordEntity1.setTime(LocalDateTime.of(2025, 12, 5, 0, 0, 0));
        batteryRecordRepository.save(batteryRecordEntity1);

        roomEntity = new RoomEntity();
        roomEntity.setRoomName("Test");
        roomEntity.setRoomId(1);
        roomEntity.setPump(pumpEntity);
        roomRepository.save(roomEntity);

        pumpEntity = new PumpEntity();
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);
        pumpEntity.setRoom(roomEntity);
        actuatorRepository.save(pumpEntity);

    }

    @Test
    void testThatTheBatteryStateIsChangedInTheDatabaseAfterStart(){
        entityManager.flush();
        entityManager.clear();
        batteryService.start(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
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
        entityManager.flush();
        entityManager.clear();
        batteryService.start(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
        batteryService.stop(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities).hasSize(2);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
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
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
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
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
        batteryService.stopCharging(batteryEntity1.getId());
        entityManager.flush();
        entityManager.clear();
        newBatteryEntity = actuatorRepository.findById(batteryEntity1.getId());
        stateRecordEntities = stateRecordRepository.findByActuatorId(batteryEntity1.getId(),stateRecordPageRequest);
        assertThat(newBatteryEntity).isPresent();
        assertThat(newBatteryEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities).hasSize(2);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.BATTERY_CHARGING);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newBatteryEntity.get().getState());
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
        Battery battery = batteryService.findBattery(batteryEntity1.getId());
        Battery batteryFound = (Battery) actuatorMapper.mapEntityToActuator(batteryEntity1, List.of(batteryRecordEntity1),null);
        BatteryRecord batteryRecord = batteryRecordMapper.mapFromEntityToBatteryRecord(batteryRecordEntity1, battery);
        assertThat(battery).isEqualTo(batteryFound);
        assertThat(battery.getBatteryRecords()).hasSize(1);
        assertThat(battery.getBatteryRecords()).contains(batteryRecord);
    }

    @Test
    void testThatNonExistingBatteryThrowsCorrectException(){
        assertThatThrownBy(()->batteryService.findBattery(40)).isInstanceOf(ActuatorNotFoundException.class);
    }

    @Test
    void testThatEmptyBatteryCantBeStarted(){
        assertThatThrownBy(()->batteryService.start(batteryEntity2.getId())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatOnlyTheNewest2016BatteryRecordsAreReturned(){
        int totalRecords = 2100;
        int expectedRecords = 2016;
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0, 0); // senere end records i setUp
        LocalDateTime[] times = new LocalDateTime[totalRecords];

        for(int i = 0; i < totalRecords; i++){
            times[i] = start.plusMinutes(5L * i);

            BatteryRecordEntity record = new BatteryRecordEntity();
            record.setBattery(batteryEntity1);
            record.setTime(times[i]);
            record.setLevel(2);
            batteryRecordRepository.save(record);

            if(i % 500 == 0){
                entityManager.flush();
                entityManager.clear();
            }
        }
        entityManager.flush();
        entityManager.clear();

        Battery foundBattery = batteryService.findBattery(batteryEntity1.getId());

        assertThat(foundBattery.getBatteryRecords()).hasSize(expectedRecords);

        assertThat(foundBattery.getBatteryRecords().getFirst().getTime())
                .isEqualTo(times[totalRecords - 1]);
    }

    @Test
    void testThatOnlyTheNewest30StateRecordsAreReturned(){
        int totalRecords = 40;
        int expectedRecords = 30;
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0, 0);
        LocalDateTime[] times = new LocalDateTime[totalRecords];

        for(int i = 0; i < totalRecords; i++){
            times[i] = start.plusMinutes(5L * i);

            StateRecordEntity record = new StateRecordEntity();
            record.setActuator(batteryEntity1);
            record.setTime(times[i]);
            record.setPreviousState(i % 2 == 0 ? ActuatorState.IDLE : ActuatorState.ACTIVE);
            record.setNewState(i % 2 == 0 ? ActuatorState.ACTIVE : ActuatorState.IDLE);
            stateRecordRepository.save(record);
        }
        entityManager.flush();
        entityManager.clear();

        Battery battery = batteryService.findBattery(batteryEntity1.getId());

        assertThat(battery.getStateRecords()).hasSize(expectedRecords);

        assertThat(battery.getStateRecords().getFirst().getTime())
                .isEqualTo(times[totalRecords - 1]);
    }

    @Test
    void testThatCustomBatteryThrowsWhenBatteryDoesNotExist(){
        assertThatThrownBy(() -> batteryService.findCustomPropertyBattery(9999, 2, 2))
                .isInstanceOf(ActuatorNotFoundException.class);
    }

    @Test
    void testThatCustomBatteryThrowsWhenActuatorIsNotABattery(){
        assertThatThrownBy(() -> batteryService.findCustomPropertyBattery(pumpEntity.getId(), 2, 2))
                .isInstanceOf(InvalidActuatorTypeException.class);
    }

    @Test
    void testThatCustomBatteryWithZeroCountsHasNoRecords(){
        BatteryRecordEntity br = new BatteryRecordEntity();
        br.setBattery(batteryEntity1);
        br.setTime(LocalDateTime.of(2026, 12, 1, 0, 0, 0));
        br.setLevel(10);
        batteryRecordRepository.save(br);

        StateRecordEntity sr = new StateRecordEntity();
        sr.setActuator(batteryEntity1);
        sr.setTime(LocalDateTime.of(2026, 12, 1, 0, 0, 0));
        sr.setPreviousState(ActuatorState.IDLE);
        sr.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr);

        entityManager.flush();
        entityManager.clear();

        Battery battery = batteryService.findCustomPropertyBattery(batteryEntity1.getId(), 0, 0);

        assertThat(battery.getId()).isEqualTo(batteryEntity1.getId());
        assertThat(battery.getBatteryRecords()).isNullOrEmpty();
        assertThat(battery.getStateRecords()).isNullOrEmpty();
    }

    @Test
    void testThatCustomBatteryLimitsBatteryAndStateRecords(){
        LocalDateTime t1 = LocalDateTime.of(2027, 12, 1, 0, 0, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 12, 1, 0, 5, 0);
        LocalDateTime t3 = LocalDateTime.of(2027, 12, 1, 0, 10, 0);

        BatteryRecordEntity br1 = new BatteryRecordEntity();
        br1.setBattery(batteryEntity1);
        br1.setTime(t1);
        br1.setLevel(10);
        batteryRecordRepository.save(br1);

        BatteryRecordEntity br2 = new BatteryRecordEntity();
        br2.setBattery(batteryEntity1);
        br2.setTime(t2);
        br2.setLevel(20);
        batteryRecordRepository.save(br2);

        BatteryRecordEntity br3 = new BatteryRecordEntity();
        br3.setBattery(batteryEntity1);
        br3.setTime(t3);
        br3.setLevel(30);
        batteryRecordRepository.save(br3);

        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(batteryEntity1);
        sr1.setTime(t1);
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        StateRecordEntity sr2 = new StateRecordEntity();
        sr2.setActuator(batteryEntity1);
        sr2.setTime(t2);
        sr2.setPreviousState(ActuatorState.ACTIVE);
        sr2.setNewState(ActuatorState.IDLE);
        stateRecordRepository.save(sr2);

        StateRecordEntity sr3 = new StateRecordEntity();
        sr3.setActuator(batteryEntity1);
        sr3.setTime(t3);
        sr3.setPreviousState(ActuatorState.IDLE);
        sr3.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr3);

        entityManager.flush();
        entityManager.clear();

        Battery battery = batteryService.findCustomPropertyBattery(batteryEntity1.getId(), 2, 2);

        assertThat(battery.getBatteryRecords()).hasSize(2);
        assertThat(battery.getStateRecords()).hasSize(2);

        assertThat(battery.getBatteryRecords().getFirst().getTime()).isEqualTo(t3);
        assertThat(battery.getBatteryRecords().getLast().getTime()).isEqualTo(t2);
        assertThat(battery.getStateRecords().getFirst().getTime()).isEqualTo(t3);
        assertThat(battery.getStateRecords().getLast().getTime()).isEqualTo(t2);
    }

    @Test
    void testThatCustomBatteryReturnsAllRecordsWhenCountIsLargerThanAvailable(){
        BatteryRecordEntity br1 = new BatteryRecordEntity();
        br1.setBattery(batteryEntity1);
        br1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        br1.setLevel(10);
        batteryRecordRepository.save(br1);

        BatteryRecordEntity br2 = new BatteryRecordEntity();
        br2.setBattery(batteryEntity1);
        br2.setTime(LocalDateTime.of(2027, 12, 1, 0, 5, 0));
        br2.setLevel(20);
        batteryRecordRepository.save(br2);

        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(batteryEntity1);
        sr1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        entityManager.flush();
        entityManager.clear();

        Battery battery = batteryService.findCustomPropertyBattery(batteryEntity1.getId(), 100, 100);

        assertThat(battery.getBatteryRecords()).hasSize(3);
        assertThat(battery.getStateRecords()).hasSize(1);
    }

    @Test
    void testThatCustomBatteryCanLimitOnlyOneKindOfRecord(){
        BatteryRecordEntity br1 = new BatteryRecordEntity();
        br1.setBattery(batteryEntity1);
        br1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        br1.setLevel(10);
        batteryRecordRepository.save(br1);

        BatteryRecordEntity br2 = new BatteryRecordEntity();
        br2.setBattery(batteryEntity1);
        br2.setTime(LocalDateTime.of(2027, 12, 1, 0, 5, 0));
        br2.setLevel(20);
        batteryRecordRepository.save(br2);

        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(batteryEntity1);
        sr1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        entityManager.flush();
        entityManager.clear();

        Battery battery = batteryService.findCustomPropertyBattery(batteryEntity1.getId(), 1, 0);

        assertThat(battery.getBatteryRecords()).hasSize(1);
        assertThat(battery.getBatteryRecords().getFirst().getTime())
                .isEqualTo(br2.getTime());
        assertThat(battery.getStateRecords()).isNullOrEmpty();
    }
}

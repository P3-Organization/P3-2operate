package dk.aau.sw3.p32operate.business.servives;

import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.exceptions.RoomNotFoundException;
import dk.aau.sw3.p32operate.business.mappers.*;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.BatteryService;
import dk.aau.sw3.p32operate.business.services.RoomService;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.*;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRecordRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@Import({RoomService.class, ActuatorMapper.class, StateRecordMapper.class, RoomMapper.class, RoomRecordMapper.class, BatteryRecordMapper.class})
public class RoomServiceTest {
    @Autowired
    IRoomService roomService;
    @Autowired
    IActuatorRepository actuatorRepository;
    @Autowired
    TestEntityManager entityManager;
    @Autowired
    IRoomRepository roomRepository;
    @Autowired
    IRoomMapper roomMapper;
    @Autowired
    IRoomRecordRepository roomRecordRepository;
    @Autowired
    IStateRecordRepository stateRecordRepository;
    @MockitoBean(name = "actuatorApi", answers = Answers.RETURNS_DEEP_STUBS)
    private RestClient actuatorClient;

    private PumpEntity pumpEntity;
    private PumpEntity pumpEntity2;
    private RoomEntity roomEntity;
    private RoomEntity roomEntity2;

    private RoomRecordEntity recordEntity1;
    private RoomRecordEntity recordEntity2;
    List<RoomRecordEntity> roomRecordEntities;


    @BeforeEach
    void setUp(){
        roomEntity = new RoomEntity();
        roomEntity.setRoomId(1);
        roomEntity.setRoomName("Test");
        roomRepository.save(roomEntity);

        roomEntity2 = new RoomEntity();
        roomEntity2.setRoomId(2);
        roomEntity2.setRoomName("Test 2");
        roomRepository.save(roomEntity2);

        pumpEntity = new PumpEntity();
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);
        pumpEntity.setRoom(roomEntity);
        actuatorRepository.save(pumpEntity);

        pumpEntity2 = new PumpEntity();
        pumpEntity2.setState(ActuatorState.IDLE);
        pumpEntity2.setType(ActuatorType.PUMP);
        pumpEntity2.setRoom(roomEntity2);
        actuatorRepository.save(pumpEntity2);

        recordEntity1 = new RoomRecordEntity();
        recordEntity1.setRoom(roomEntity);
        recordEntity1.setTime(LocalDateTime.of(2026, 11, 11, 10, 0, 0));
        recordEntity1.setHumidity(45.0);
        recordEntity1.setHoaHumidity(50.0);
        recordEntity1.setTemperature(20.5);
        recordEntity1.setHoaTemperature(19.0);
        recordEntity1.setSignalTemperature(17.4);
        roomRecordRepository.save(recordEntity1);

        recordEntity2 = new RoomRecordEntity();
        recordEntity2.setRoom(roomEntity);
        recordEntity2.setTime(LocalDateTime.of(2026, 11, 11, 11, 0, 0));
        recordEntity2.setHumidity(46.5);
        recordEntity2.setHoaHumidity(51.0);
        recordEntity2.setTemperature(21.0);
        recordEntity2.setHoaTemperature(19.5);
        recordEntity2.setSignalTemperature(17.8);
        roomRecordRepository.save(recordEntity2);

        roomRecordEntities = new ArrayList<>();
        roomRecordEntities.add(recordEntity1);
        roomRecordEntities.add(recordEntity2);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testThatThePumpStateIsChangedInTheDatabaseAfterStart(){
        roomService.startPump(roomEntity.getRoomName());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newPumpEntity = actuatorRepository.findById(pumpEntity.getId());
        assertThat(newPumpEntity).isPresent();
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(newPumpEntity.get().getId(),stateRecordPageRequest);
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInPumpStart(){
        roomService.startPump(roomEntity.getRoomName());
        assertThatThrownBy(()->roomService.startPump(roomEntity.getRoomName())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatThePumpStateIsChangedInTheDatabaseAfterStop(){
        roomService.startPump(roomEntity.getRoomName());
        entityManager.flush();
        entityManager.clear();
        Optional<ActuatorEntity> newPumpEntity = actuatorRepository.findById(pumpEntity.getId());
        assertThat(newPumpEntity).isPresent();
        PageRequest stateRecordPageRequest = PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "time"));
        List<StateRecordEntity> stateRecordEntities = stateRecordRepository.findByActuatorId(newPumpEntity.get().getId(),stateRecordPageRequest);
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities).hasSize(1);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
        roomService.stopPump(roomEntity.getRoomName());
        entityManager.flush();
        entityManager.clear();
        newPumpEntity = actuatorRepository.findById(pumpEntity.getId());
        stateRecordEntities = stateRecordRepository.findByActuatorId(newPumpEntity.get().getId(),stateRecordPageRequest);
        assertThat(newPumpEntity).isPresent();
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(stateRecordEntities).hasSize(2);
        assertThat(stateRecordEntities.getFirst().getPreviousState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(stateRecordEntities.getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
    }

    @Test
    void testThatCorrectExceptionIsThrownUponIllegalStateInPumpStop(){
        assertThatThrownBy(()->roomService.stopPump(roomEntity.getRoomName())).isInstanceOf(InvalidActuatorStateException.class);
    }

    @Test
    void testThatRoomCanBeFoundById(){
        Room foundRoom = roomService.findRoom(roomEntity.getRoomId());
        Optional<RoomEntity> foundRoomEntity = roomRepository.findByRoomId(roomEntity.getRoomId());
        assertThat(foundRoom).isNotNull();
        assertThat(foundRoom).isEqualTo(roomMapper.mapFromEntityToRoom(foundRoomEntity.get(), roomRecordEntities,null ));
        assertThat(foundRoom.getRecords()).hasSize(2);
    }

    @Test
    void testThatRoomCanBeFoundByName(){
        Room foundRoom = roomService.findRoom(roomEntity.getRoomName());
        Optional<RoomEntity> foundRoomEntity = roomRepository.findByRoomId(roomEntity.getRoomId());
        assertThat(foundRoom).isNotNull();
        assertThat(foundRoom).isEqualTo(roomMapper.mapFromEntityToRoom(foundRoomEntity.get(), roomRecordEntities, null));
        assertThat(foundRoom.getRecords()).hasSize(2);
    }

    @Test
    void testThatNonExistingRoomThrowsCorrectExceptionById(){
        assertThatThrownBy(()->roomService.findRoom(20)).isInstanceOf(RoomNotFoundException.class);
    }

    @Test
    void testThatNonExistingRoomThrowsCorrectExceptionByName(){
        assertThatThrownBy(()->roomService.findRoom("Does not exist")).isInstanceOf(RoomNotFoundException.class);
    }

    @Test
    void testThatOnlyTheNewest2016RecordsAreReturned(){
        int totalRecords = 2100;
        int expectedRecords = 2016;
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0, 0); // senere end records i setUp
        LocalDateTime[] times = new LocalDateTime[totalRecords];

        for(int i = 0; i < totalRecords; i++){
            times[i] = start.plusMinutes(5L * i);

            RoomRecordEntity record = new RoomRecordEntity();
            record.setRoom(roomEntity);
            record.setTime(times[i]);
            record.setHumidity(40.0 + (i % 10));
            record.setHoaHumidity(50.0);
            record.setTemperature(20.0 + (i % 5));
            record.setHoaTemperature(19.0);
            record.setSignalTemperature(17.0);
            roomRecordRepository.save(record);

            if(i % 500 == 0){
                entityManager.flush();
                entityManager.clear();
            }
        }
        entityManager.flush();
        entityManager.clear();

        Room foundRoom = roomService.findRoom(roomEntity.getRoomId());

        assertThat(foundRoom.getRecords()).hasSize(expectedRecords);

        assertThat(foundRoom.getRecords().getFirst().getTime())
                .isEqualTo(times[totalRecords - 1]);
    }

    @Test
    void testThatOnlyTheNewest30StateRecordsAreReturnedForPump() {
        int totalRecords = 40;
        int expectedRecords = 30;
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0, 0);
        LocalDateTime[] times = new LocalDateTime[totalRecords];

        for (int i = 0; i < totalRecords; i++) {
            times[i] = start.plusMinutes(5L * i);

            StateRecordEntity record = new StateRecordEntity();
            record.setActuator(pumpEntity);
            record.setTime(times[i]);
            record.setPreviousState(i % 2 == 0 ? ActuatorState.IDLE : ActuatorState.ACTIVE);
            record.setNewState(i % 2 == 0 ? ActuatorState.ACTIVE : ActuatorState.IDLE);
            stateRecordRepository.save(record);
        }
        entityManager.flush();
        entityManager.clear();

        Room foundRoom = roomService.findRoom(roomEntity.getRoomId());

        assertThat(foundRoom.getPump().getStateRecords()).hasSize(expectedRecords);

        assertThat(foundRoom.getPump().getStateRecords().getFirst().getTime())
                .isEqualTo(times[totalRecords - 1]);

    }

    @Test
    void testThatCustomRoomByIdThrowsWhenRoomDoesNotExist(){
        assertThatThrownBy(() -> roomService.findCustomOptionsRoom(9999, 2, 2))
                .isInstanceOf(RoomNotFoundException.class);
    }

    @Test
    void testThatCustomRoomByNameThrowsWhenRoomDoesNotExist(){
        assertThatThrownBy(() -> roomService.findCustomOptionsRoom("Does not exist", 2, 2))
                .isInstanceOf(RoomNotFoundException.class);
    }

    @Test
    void testThatCustomRoomWithZeroCountsHasNoRecords(){
        StateRecordEntity sr = new StateRecordEntity();
        sr.setActuator(pumpEntity);
        sr.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        sr.setPreviousState(ActuatorState.IDLE);
        sr.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr);

        entityManager.flush();
        entityManager.clear();

        Room room = roomService.findCustomOptionsRoom(roomEntity.getRoomId(), 0, 0);

        assertThat(room.getRoomId()).isEqualTo(roomEntity.getRoomId());
        assertThat(room.getRecords()).isNullOrEmpty();
        assertThat(room.getPump().getStateRecords()).isNullOrEmpty();
    }

    @Test
    void testThatCustomRoomByIdLimitsRoomAndStateRecords(){
        LocalDateTime t1 = LocalDateTime.of(2027, 12, 1, 0, 0, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 12, 1, 0, 5, 0);
        LocalDateTime t3 = LocalDateTime.of(2027, 12, 1, 0, 10, 0);

        RoomRecordEntity rr1 = new RoomRecordEntity();
        rr1.setRoom(roomEntity);
        rr1.setTime(t1);
        rr1.setTemperature(20.0);
        roomRecordRepository.save(rr1);

        RoomRecordEntity rr2 = new RoomRecordEntity();
        rr2.setRoom(roomEntity);
        rr2.setTime(t2);
        rr2.setTemperature(21.0);
        roomRecordRepository.save(rr2);

        RoomRecordEntity rr3 = new RoomRecordEntity();
        rr3.setRoom(roomEntity);
        rr3.setTime(t3);
        rr3.setTemperature(22.0);
        roomRecordRepository.save(rr3);

        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(pumpEntity);
        sr1.setTime(t1);
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        StateRecordEntity sr2 = new StateRecordEntity();
        sr2.setActuator(pumpEntity);
        sr2.setTime(t2);
        sr2.setPreviousState(ActuatorState.ACTIVE);
        sr2.setNewState(ActuatorState.IDLE);
        stateRecordRepository.save(sr2);

        StateRecordEntity sr3 = new StateRecordEntity();
        sr3.setActuator(pumpEntity);
        sr3.setTime(t3);
        sr3.setPreviousState(ActuatorState.IDLE);
        sr3.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr3);

        entityManager.flush();
        entityManager.clear();

        Room room = roomService.findCustomOptionsRoom(roomEntity.getRoomId(), 2, 2);

        assertThat(room.getRecords()).hasSize(2);
        assertThat(room.getPump().getStateRecords()).hasSize(2);

        // Nyeste først
        assertThat(room.getRecords().getFirst().getTime()).isEqualTo(t3);
        assertThat(room.getRecords().getLast().getTime()).isEqualTo(t2);
        assertThat(room.getPump().getStateRecords().getFirst().getTime()).isEqualTo(t3);
        assertThat(room.getPump().getStateRecords().getLast().getTime()).isEqualTo(t2);
    }

    @Test
    void testThatCustomRoomByNameLimitsRoomAndStateRecords(){
        LocalDateTime t1 = LocalDateTime.of(2027, 12, 1, 0, 0, 0);
        LocalDateTime t2 = LocalDateTime.of(2027, 12, 1, 0, 5, 0);

        RoomRecordEntity rr1 = new RoomRecordEntity();
        rr1.setRoom(roomEntity);
        rr1.setTime(t1);
        rr1.setTemperature(20.0);
        roomRecordRepository.save(rr1);

        RoomRecordEntity rr2 = new RoomRecordEntity();
        rr2.setRoom(roomEntity);
        rr2.setTime(t2);
        rr2.setTemperature(21.0);
        roomRecordRepository.save(rr2);

        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(pumpEntity);
        sr1.setTime(t1);
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        StateRecordEntity sr2 = new StateRecordEntity();
        sr2.setActuator(pumpEntity);
        sr2.setTime(t2);
        sr2.setPreviousState(ActuatorState.ACTIVE);
        sr2.setNewState(ActuatorState.IDLE);
        stateRecordRepository.save(sr2);

        entityManager.flush();
        entityManager.clear();

        Room room = roomService.findCustomOptionsRoom(roomEntity.getRoomName(), 1, 1);

        assertThat(room.getRecords()).hasSize(1);
        assertThat(room.getRecords().getFirst().getTime()).isEqualTo(t2);
        assertThat(room.getPump().getStateRecords()).hasSize(1);
        assertThat(room.getPump().getStateRecords().getFirst().getTime()).isEqualTo(t2);
    }

    @Test
    void testThatCustomRoomReturnsAllRecordsWhenCountIsLargerThanAvailable(){
        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(pumpEntity);
        sr1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        entityManager.flush();
        entityManager.clear();

        Room room = roomService.findCustomOptionsRoom(roomEntity.getRoomId(), 100, 100);

        // 2 fra setUp
        assertThat(room.getRecords()).hasSize(2);
        assertThat(room.getPump().getStateRecords()).hasSize(1);
    }

    @Test
    void testThatCustomRoomCanLimitOnlyOneKindOfRecord(){
        StateRecordEntity sr1 = new StateRecordEntity();
        sr1.setActuator(pumpEntity);
        sr1.setTime(LocalDateTime.of(2027, 12, 1, 0, 0, 0));
        sr1.setPreviousState(ActuatorState.IDLE);
        sr1.setNewState(ActuatorState.ACTIVE);
        stateRecordRepository.save(sr1);

        entityManager.flush();
        entityManager.clear();

        Room room = roomService.findCustomOptionsRoom(roomEntity.getRoomId(), 1, 0);

        assertThat(room.getRecords()).hasSize(1);
        // Nyeste af de 2 fra setUp
        assertThat(room.getRecords().getFirst().getTime())
                .isEqualTo(LocalDateTime.of(2026, 11, 11, 11, 0, 0));
        assertThat(room.getPump().getStateRecords()).isNullOrEmpty();
    }

    @Test
    void testThatAllRoomsCanBeFound(){
        entityManager.flush();
        entityManager.clear();
        List<Room> rooms = roomService.findAllRooms();
        assertThat(rooms).hasSize(2);
        assertThat(rooms)
                .extracting(Room::getRoomId)
                .containsExactlyInAnyOrder(1, 2);
    }
}

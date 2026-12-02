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

    private PumpEntity pumpEntity;
    private RoomEntity roomEntity;

    @BeforeEach
    void setUp(){
        roomEntity = new RoomEntity();
        roomEntity.setRoomId(1);
        roomEntity.setRoomName("Test");
        roomEntity.setRoomRecordings(new ArrayList<>());
        roomRepository.save(roomEntity);

        pumpEntity = new PumpEntity();
        pumpEntity.setStateRecords(new ArrayList<>());
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);
        pumpEntity.setRoom(roomEntity);
        actuatorRepository.save(pumpEntity);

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
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newPumpEntity.get().getStateRecords()).hasSize(1);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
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
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newPumpEntity.get().getStateRecords()).hasSize(1);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
        roomService.stopPump(roomEntity.getRoomName());
        entityManager.flush();
        entityManager.clear();
         newPumpEntity = actuatorRepository.findById(pumpEntity.getId());
        assertThat(newPumpEntity).isPresent();
        assertThat(newPumpEntity.get().getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(newPumpEntity.get().getStateRecords()).hasSize(2);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getPreviousState()).isEqualTo(ActuatorState.ACTIVE);
        assertThat(newPumpEntity.get().getStateRecords().getFirst().getNewState()).isEqualTo(newPumpEntity.get().getState());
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
        assertThat(foundRoom).isEqualTo(roomMapper.mapFromEntityToRoom(foundRoomEntity.get()));
    }

    @Test
    void testThatRoomCanBeFoundByName(){
        Room foundRoom = roomService.findRoom(roomEntity.getRoomName());
        Optional<RoomEntity> foundRoomEntity = roomRepository.findByRoomId(roomEntity.getRoomId());
        assertThat(foundRoom).isNotNull();
        assertThat(foundRoom).isEqualTo(roomMapper.mapFromEntityToRoom(foundRoomEntity.get()));
    }

    @Test
    void testThatNonExistingRoomThrowsCorrectExceptionById(){
        assertThatThrownBy(()->roomService.findRoom(20)).isInstanceOf(RoomNotFoundException.class);
    }

    @Test
    void testThatNonExistingRoomThrowsCorrectExceptionByName(){
        assertThatThrownBy(()->roomService.findRoom("Does not exist")).isInstanceOf(RoomNotFoundException.class);
    }
}

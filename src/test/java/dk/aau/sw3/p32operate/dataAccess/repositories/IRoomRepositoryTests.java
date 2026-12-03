package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class IRoomRepositoryTests {
    @Autowired
    private IRoomRepository roomRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IRoomRecordRepository roomRecordRepository;

    RoomEntity testRoom1;
    RoomEntity testRoom2;
    RoomEntity testRoom3;

    @BeforeEach
    public void setUp(){
        testRoom1 = new RoomEntity();
        testRoom1.setRoomId(1);
        testRoom1.setRoomName("Test room 1");
        roomRepository.save(testRoom1);

        testRoom2 = new RoomEntity();
        testRoom2.setRoomId(2);
        testRoom2.setRoomName("Test room 2");
        roomRepository.save(testRoom2);

        testRoom3 = new RoomEntity();
        testRoom3.setRoomId(3);
        testRoom3.setRoomName("Test room 3");
        roomRepository.save(testRoom3);
    }

    @Test
    void testThatInsertedRoomCanBeFound(){
        Optional<RoomEntity> room = roomRepository.findByRoomId(testRoom1.getRoomId());
        assertThat(room).isPresent();
        assertThat(room.get()).isEqualTo(testRoom1);
    }

    @Test
    void testThatAllInsertedRoomsCanBeFound(){
        List<RoomEntity> entities = roomRepository.findAll();
        assertThat(entities).hasSize(3);
        assertThat(entities).contains(testRoom1, testRoom2, testRoom3);
    }

    @Test
    void testThatNonExistingEntityReturnEmpty(){
        Optional<RoomEntity> entity = roomRepository.findByRoomId(5);
        assertThat(entity).isEmpty();
    }

    @Test
    void testThatRoomCantBeDeleted(){
        RoomRecordEntity record = new RoomRecordEntity();
        record.setRoom(testRoom1);
        record.setTime(LocalDateTime.now());
        record.setTemperature(21.0);
        roomRecordRepository.save(record);
        entityManager.flush();


        assertThatThrownBy(()->{
            roomRepository.delete(testRoom1);
            entityManager.flush();
        }).isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void testThatRoomCanBeFoundByName(){
        Optional<RoomEntity> entity = roomRepository.findByRoomName(testRoom2.getRoomName());
        assertThat(entity).isPresent();
        assertThat(entity.get()).isEqualTo(testRoom2);
    }
}

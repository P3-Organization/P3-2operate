package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
public class IActuatorRepositoryTests {
    @Autowired
    IActuatorRepository actuatorRepository;
    @Autowired
    IRoomRepository roomRepository;
    @Autowired
    TestEntityManager entityManager;

    private BatteryEntity batteryEntity;
    private RoomEntity roomEntity;
    private PumpEntity pumpEntity;

    @BeforeEach
    void setUp(){
        batteryEntity = new BatteryEntity();
        batteryEntity.setCapacity(200.4);
        batteryEntity.setLevel(10.4);
        batteryEntity.setType(ActuatorType.BATTERY);
        batteryEntity.setState(ActuatorState.IDLE);
        actuatorRepository.save(batteryEntity);

        roomEntity = new RoomEntity();
        roomEntity.setRoomId(1);
        roomEntity.setRoomName("Test room");
        roomRepository.save(roomEntity);

        pumpEntity = new PumpEntity();
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);
        pumpEntity.setRoom(roomEntity);
        actuatorRepository.save(pumpEntity);
        System.out.println("Pump ID: " + pumpEntity.getId());
        System.out.println("Room ID: " + pumpEntity.getRoom().getRoomId());
    }

    @Test
    void testThatActuatorsCanBeFound(){
        Optional<ActuatorEntity> actuatorEntity = actuatorRepository.findById(batteryEntity.getId());
        assertThat(actuatorEntity).isPresent();
        assertThat(actuatorEntity.get()).isInstanceOf(BatteryEntity.class);
        BatteryEntity battery = (BatteryEntity) actuatorEntity.get();
        assertThat(battery.getCapacity()).isEqualTo(200.4);
        assertThat(battery.getLevel()).isEqualTo(10.4);
        assertThat(battery.getType()).isEqualTo(ActuatorType.BATTERY);
        assertThat(battery.getState()).isEqualTo(ActuatorState.IDLE);

        actuatorEntity = actuatorRepository.findById(pumpEntity.getId());
        assertThat(actuatorEntity).isPresent();
        assertThat(actuatorEntity.get()).isInstanceOf(PumpEntity.class);
        PumpEntity pump = (PumpEntity) actuatorEntity.get();
        assertThat(pump.getRoom()).isEqualTo(roomEntity);
        assertThat(pump.getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(pump.getType()).isEqualTo(ActuatorType.PUMP);

    }

    @Test
    void testThatPumpCanBeFoundFromRoom(){
        entityManager.flush();
        entityManager.clear();

        Optional<RoomEntity> testRoom = roomRepository.findByRoomId(roomEntity.getRoomId());
        assertThat(testRoom).isPresent();
        System.out.println(testRoom.get().getRoomName());
        PumpEntity pump = testRoom.get().getPump();
        System.out.println(testRoom.get().getPump());
        assertThat(pump).isNotNull();
        assertThat(pump.getState()).isEqualTo(ActuatorState.IDLE);
        assertThat(pump.getType()).isEqualTo(ActuatorType.PUMP);

    }
}

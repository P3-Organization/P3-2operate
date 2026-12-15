package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository; // adjust package
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRecordRepository;       // adjust package
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.*;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.Temporal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
public class RoomControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IRoomRepository roomRepository;

    @Autowired
    private IRoomRecordRepository roomRecordRepository;

    @Autowired
    private IActuatorRepository actuatorRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void getLatestMeasurementsReturnsOneEntryPerRoom() throws Exception {
        RoomEntity room1 = createRoomWithPump(1, "Køkken");
        RoomEntity room2 = createRoomWithPump(2, "Rum 62");
        RoomEntity room3 = createRoomWithPump(3, "Fjord stuen");

        createRecord(room1, 23, LocalDateTime.now());
        createRecord(room2, 19, LocalDateTime.now());
        createRecord(room3, 17, LocalDateTime.now());
        createRecord(room3, 18.5, LocalDateTime.now().minusHours(1));

        mockMvc.perform(get("/api/v1/rooms/measurements")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void getLatestMeasurements_returnsRoomWithNoRecords() throws Exception {
        createRoomWithPump(1, "Empty room");
        flushAndClear();

        mockMvc.perform(get("/api/v1/rooms/measurements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1))); // It will still return a room, but with no room record
    }

    @Test
    void getLatestMeasurements_returnsEmptyListWhenNoRooms() throws Exception {
        mockMvc.perform(get("/api/v1/rooms/measurements"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // Helper methods

    private RoomEntity createRoomWithPump(int id, String name) {
        RoomEntity room = new RoomEntity();
        room.setRoomId(id);
        room.setRoomName(name);
        entityManager.persist(room);

        PumpEntity pump = new PumpEntity();
        pump.setRoom(room);
        pump.setState(ActuatorState.IDLE);
        entityManager.persist(pump);

        room.setPump(pump);
        return room;
    }

    private RoomRecordEntity createRecord(RoomEntity room, double temperature, LocalDateTime time) {
        RoomRecordEntity record = new RoomRecordEntity();
        record.setRoom(room);
        record.setTime(time);
        record.setTemperature(temperature);
        record.setHumidity(45.0);
        entityManager.persist(record);
        return record;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}

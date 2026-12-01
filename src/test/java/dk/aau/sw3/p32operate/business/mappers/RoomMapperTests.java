package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import static org.assertj.core.api.Assertions.assertThat;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomRecordMapper;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@ExtendWith(SpringExtension.class)
public class RoomMapperTests {
    @Autowired
    IRoomMapper roomMapper;

    @Autowired
    IRoomRecordMapper recordMapper;

    @Autowired
    IActuatorMapper actuatorMapper;

    @Test
    public void testThatRoomEntityIsMappedCorrectlyAndRoomRecord(){
        List<RoomRecordEntity> roomRecordEntities = new ArrayList<>();
        RoomEntity roomEntity = new RoomEntity();
        RoomRecordEntity roomRecordEntity = new RoomRecordEntity(
                1,
                roomEntity,
                LocalDateTime.of(2026,11,11,0,0,0),
                20.5,
                null,
                46.4,
                19.2,
                17.4);

        roomRecordEntities.add(roomRecordEntity);

        PumpEntity pumpEntity = new PumpEntity();
        pumpEntity.setRoom(roomEntity);
        pumpEntity.setId(1);
        pumpEntity.setState(ActuatorState.IDLE);
        pumpEntity.setType(ActuatorType.PUMP);

        Pump pump = (Pump) actuatorMapper.mapEntityToActuator(pumpEntity);

        roomEntity.setRoomName("Test room");
        roomEntity.setRoomId(1);
        roomEntity.setRoomRecordings(roomRecordEntities);
        roomEntity.setPump(pumpEntity);

        Room room = roomMapper.mapFromEntityToRoom(roomEntity);
        RoomRecord roomRecord =recordMapper.mapFromEntityToRoomRecord(roomRecordEntity, room);
        assertThat(room.getRoomId()).isEqualTo(1);
        assertThat(room.getRoomName()).isEqualTo("Test room");
        assertThat(room.getRecords().getFirst()).isEqualTo(roomRecord);
        assertThat(room.getRecords()).hasSize(1);
        assertThat(room.getPump()).isEqualTo(pump);
    }

    @Test
    void testThatRoomIsMappedCorrectlyToEntity(){
        List<RoomRecord> roomRecords = new ArrayList<>();
        Room room = new Room();
        RoomRecord roomRecord = new RoomRecord(
                1,
                room,
                LocalDateTime.of(2026,11,11,0,0,0),
                20.5,
                null,
                46.4,
                19.2,
                17.4);

        roomRecords.add(roomRecord);

        Pump pump = new Pump();
        pump.setRoom(room);
        pump.setState(ActuatorState.IDLE);
        pump.setId(1);
        pump.setActuatorType(ActuatorType.PUMP);
        pump.setStateRecords(new ArrayList<>());

        room.setRoomName("Test room");
        room.setRoomId(1);
        room.setRecords(roomRecords);
        room.setPump(pump);

        RoomEntity roomEntity = roomMapper.mapFromRoomToEntity(room);
        PumpEntity pumpEntity = (PumpEntity) actuatorMapper.mapActuatorToEntity(pump, roomEntity);
        RoomRecordEntity roomRecordEntity = recordMapper.mapFromRoomRecordToEntity(roomRecord, roomEntity);
        assertThat(roomEntity.getRoomId()).isEqualTo(room.getRoomId());
        assertThat(roomEntity.getRoomName()).isEqualTo(room.getRoomName());
        assertThat(roomEntity.getRoomRecordings().getFirst()).isEqualTo(roomRecordEntity);
        assertThat(roomEntity.getRoomRecordings()).hasSize(1);
        assertThat(roomEntity.getPump()).isEqualTo(pumpEntity);
    }
}

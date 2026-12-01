package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomRecordMapper;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
//A mapper class that converts RoomEntity objects from the data access layer into Room models used in the business layer, including all of the room's records
public class RoomMapper implements IRoomMapper {
    //Mapper used to convert each RoomRecordEntity belonging to a room into a RoomRecord model
    private final IRoomRecordMapper recordMapper;

    public RoomMapper(IRoomRecordMapper roomRecordMapper){
        recordMapper = roomRecordMapper;
    }

    //Maps a single RoomEntity to a Room model by mapping each of its room recordings to a RoomRecord and copying its id and name.
    //The Room is created first so that it can be passed to the record mapper, which links each record back to its room
    @Override
    public Room mapToRoom(RoomEntity roomEntity){
        List<RoomRecord> records = new ArrayList<>();
        Room room = new Room();
        for(RoomRecordEntity re : roomEntity.getRoomRecordings()){
            records.add(recordMapper.mapToRoomRecord(re, room));
        }
        room.setRecords(records);
        room.setRoomId(roomEntity.getRoomId());
        room.setRoomName(roomEntity.getRoomName());
        return room;
    }
}

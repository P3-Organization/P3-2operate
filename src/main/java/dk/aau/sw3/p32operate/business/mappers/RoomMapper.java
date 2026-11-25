package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomRecordMapper;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoomMapper implements IRoomMapper {
    private final IRoomRecordMapper recordMapper;
    private final IActuatorMapper actuatorMapper;

    public RoomMapper(IRoomRecordMapper roomRecordMapper, IActuatorMapper actuatorMapper){
        recordMapper = roomRecordMapper;
        this.actuatorMapper = actuatorMapper;
    }

    @Override
    public Room mapToRoom(RoomEntity roomEntity){
        List<RoomRecord> records = new ArrayList<>();
        Room room = new Room();
        for(RoomRecordEntity re : roomEntity.getRoomRecordings()){
            records.add(recordMapper.mapToRoomRecord(re, room));
        }
        Pump pump = (Pump) actuatorMapper.mapEntityToActuator(roomEntity.getPump());
        room.setPump(pump);
        room.setRecords(records);
        room.setRoomId(roomEntity.getRoomId());
        room.setRoomName(roomEntity.getRoomName());

        //I can simply take the first because they are ordered by hibernate
        RoomRecord latestRecord = room.getRecords().getFirst();
        room.setHoaHumidity(latestRecord.getHoaHumidity());
        room.setHumidity(latestRecord.getHumidity());
        room.setTemperature(latestRecord.getTemperature());
        room.setHoaTemperature(latestRecord.getHoaTemperature());

        return room;
    }
}

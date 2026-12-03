package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomRecordMapper;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoomMapper implements IRoomMapper {
    private final IRoomRecordMapper recordMapper;
    private final IActuatorMapper actuatorMapper;
    private final IRoomRecordRepository roomRecordRepository;

    public RoomMapper(IRoomRecordMapper roomRecordMapper, IActuatorMapper actuatorMapper, IRoomRecordRepository roomRecordRepository){
        recordMapper = roomRecordMapper;
        this.actuatorMapper = actuatorMapper;
        this.roomRecordRepository = roomRecordRepository;
    }

    @Override
    public Room mapFromEntityToRoom(RoomEntity roomEntity, List<RoomRecordEntity> roomRecordEntities, List<StateRecordEntity> stateRecordEntities){
        List<RoomRecord> records = new ArrayList<>();
        Room room = new Room();
        if( roomRecordEntities != null && !roomRecordEntities.isEmpty()){
            for(RoomRecordEntity roomRecordEntity : roomRecordEntities){
                records.add(recordMapper.mapFromEntityToRoomRecord(roomRecordEntity, room));
            }
        }
        Pump pump = (Pump) actuatorMapper.mapEntityToActuator(roomEntity.getPump(), room, stateRecordEntities);
        room.setPump(pump);
        room.setRecords(records);
        room.setRoomId(roomEntity.getRoomId());
        room.setRoomName(roomEntity.getRoomName());

        //I can simply take the first because they are ordered by hibernate
        if(!room.getRecords().isEmpty()) {
            RoomRecord latestRecord = room.getRecords().getFirst();
            room.setHoaHumidity(latestRecord.getHoaHumidity());
            room.setHumidity(latestRecord.getHumidity());
            room.setTemperature(latestRecord.getTemperature());
            room.setHoaTemperature(latestRecord.getHoaTemperature());
        }

        return room;
    }

    @Override
    public RoomEntity mapFromRoomToEntity(Room room) {
        RoomEntity roomEntity = new RoomEntity();
        PumpEntity pump = (PumpEntity) actuatorMapper.mapActuatorToEntity(room.getPump(), roomEntity);
        roomEntity.setPump(pump);
        roomEntity.setRoomId(room.getRoomId());
        roomEntity.setRoomName(room.getRoomName());

        return roomEntity;
    }
}

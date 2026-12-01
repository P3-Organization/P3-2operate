package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomRecordMapper;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import org.springframework.stereotype.Component;

@Component
//A mapper class that converts RoomRecordEntity objects from the data access layer into RoomRecord models used in the business layer
public class RoomRecordMapper implements IRoomRecordMapper {

    //Maps a single RoomRecordEntity to a RoomRecord model by copying its id, time, humidity and temperature measurements (including the HOA and signal values).
    //The Room is passed in as a parameter so that the record can hold a reference to the room it belongs to
    @Override
    public RoomRecord mapToRoomRecord(RoomRecordEntity roomRecordEntity, Room room){
        return new RoomRecord(
                roomRecordEntity.getId(),
                room,
                roomRecordEntity.getTime(),
                roomRecordEntity.getHumidity(),
                roomRecordEntity.getHoaHumidity(),
                roomRecordEntity.getTemperature(),
                roomRecordEntity.getHoaTemperature(),
                roomRecordEntity.getSignalTemperature()
        );
    }
}

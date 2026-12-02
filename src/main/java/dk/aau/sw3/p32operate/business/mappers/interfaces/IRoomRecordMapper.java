package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;

public interface IRoomRecordMapper {
    RoomRecord mapFromEntityToRoomRecord(RoomRecordEntity roomRecordEntity, Room room);

    RoomRecordEntity mapFromRoomRecordToEntity(RoomRecord roomRecord, RoomEntity roomEntity);
}

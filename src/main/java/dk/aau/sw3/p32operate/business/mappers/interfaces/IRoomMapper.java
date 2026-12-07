package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;

import java.util.List;

public interface IRoomMapper {
    Room mapFromEntityToRoom(RoomEntity roomEntity, List<RoomRecordEntity> roomRecordEntities, List<StateRecordEntity> stateRecordEntities);

    RoomEntity mapFromRoomToEntity(Room room);
}

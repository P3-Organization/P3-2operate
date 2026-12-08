package dk.aau.sw3.p32operate.presentation.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.presentation.dto.RoomDTO;
import dk.aau.sw3.p32operate.presentation.dto.RoomFrontendDTO;

import java.util.List;

public interface IRoomDTOMapper {
    RoomDTO mapToRoomDTO(Room room);
    List<RoomDTO> mapToRoomDTOList(List<Room> rooms);
    RoomFrontendDTO mapToRoomFrontendDTO(Room room);
    List<RoomFrontendDTO> mapToRoomFrontendDTOList(List<Room> room);
}

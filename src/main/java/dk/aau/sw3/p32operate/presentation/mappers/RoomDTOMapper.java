package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.presentation.dto.RoomDTO;
import dk.aau.sw3.p32operate.presentation.dto.RoomFrontendDTO;
import dk.aau.sw3.p32operate.presentation.dto.RoomRecordDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IRoomDTOMapper;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IRoomRecordDTOMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoomDTOMapper implements IRoomDTOMapper {
    IRoomRecordDTOMapper recordDTOMapper;

    public RoomDTOMapper(IRoomRecordDTOMapper mapper){
        this.recordDTOMapper = mapper;
    }

    @Override
    public RoomDTO mapToRoomDTO(Room room){
        List<RoomRecordDTO> records = new ArrayList<>();
        RoomDTO roomDTO = new RoomDTO(
                room.getRoomId(),
                room.getRoomName(),
                room.getPump().getState(),
                room.getHumidity(),
                room.getHoaHumidity(),
                room.getTemperature(),
                room.getHoaTemperature(),
                records);
        if(room.getRecords() != null && room.getRecords().size() > 0){
            for(RoomRecord re : room.getRecords()){
                records.add(recordDTOMapper.mapToRoomRecordDTO(re));
            }
        }
        return roomDTO;
    }

    public List<RoomDTO> mapToRoomDTOList(List<Room> rooms) {
        List<RoomDTO> roomDTOs = new ArrayList<>();
        for (Room r : rooms) {
            roomDTOs.add(mapToRoomDTO(r));
        }
        return roomDTOs;
    }

    public RoomFrontendDTO mapToRoomFrontendDTO(Room room) {
        return new RoomFrontendDTO(
                room.getRoomId(),
                room.getRoomName(),
                room.getHumidity(),
                room.getHoaHumidity(),
                room.getTemperature(),
                room.getHoaTemperature()
        );
    }

    public List<RoomFrontendDTO> mapToRoomFrontendDTOList(List<Room> rooms) {
        List<RoomFrontendDTO> roomFrontendDTOs = new ArrayList<>();
        for (Room r : rooms) {
            roomFrontendDTOs.add(mapToRoomFrontendDTO(r));
        }
        return roomFrontendDTOs;
    }
}

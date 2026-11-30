package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.presentation.dto.RoomDTO;
import dk.aau.sw3.p32operate.presentation.dto.RoomRecordDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IRoomDTOMapper;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IRoomRecordDTOMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RoomDTOMapper implements IRoomDTOMapper {
    //mapper used to cnvert room records into DTO's
    IRoomRecordDTOMapper recordDTOMapper;

    //injects the roomrecordmapper through the constructor
    public RoomDTOMapper(IRoomRecordDTOMapper mapper){
        this.recordDTOMapper = mapper;
    }

    //converts a room model into a DTO along with its records
    @Override
    public RoomDTO mapToRoomDTO(Room room){
        List<RoomRecordDTO> records = new ArrayList<>();
        RoomDTO roomDTO = new RoomDTO(room.getRoomId(),room.getRoomName(),records);
        for(RoomRecord re : room.getRecords()){
            records.add(recordDTOMapper.mapToRoomRecordDTO(re, roomDTO));
        }
        return roomDTO;
    }
}

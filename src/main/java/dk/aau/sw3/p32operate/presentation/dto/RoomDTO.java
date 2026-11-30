package dk.aau.sw3.p32operate.presentation.dto;
import java.util.List;

//DTO used to transfer room information and its records
public record RoomDTO(
        Integer roomId,
        String roomName,

        List<RoomRecordDTO> roomRecordDTOS
) {
}

package dk.aau.sw3.p32operate.presentation.dto;
import java.time.LocalDateTime;

//DTO used to transfer sensor measurements and info about the room
public record RoomRecordDTO(
        Integer id,
        RoomDTO room,
        LocalDateTime time,
        Double humidity,
        Double hoaHumidity,
        Double temperature,
        Double hoaTemperature,
        Double signalTemperature
) {
}

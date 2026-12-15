package dk.aau.sw3.p32operate.presentation.dto;
import java.time.LocalDateTime;


public record RoomRecordDTO(
        Integer id,
        LocalDateTime time,
        Double humidity,
        Double hoaHumidity,
        Double temperature,
        Double hoaTemperature,
        Double signalTemperature
) {
}

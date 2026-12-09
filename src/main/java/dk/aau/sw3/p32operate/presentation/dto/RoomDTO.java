package dk.aau.sw3.p32operate.presentation.dto;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;

import java.util.List;

public record RoomDTO(
        Integer roomId,
        String roomName,
        ActuatorState actuatorState,

        Double humidity,
        Double hoaHumidity,
        Double temperature,
        Double hoaTemperature,

        List<RoomRecordDTO> roomRecordDTOS
) {
}

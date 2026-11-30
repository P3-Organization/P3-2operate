package dk.aau.sw3.p32operate.presentation.dto;


import java.time.LocalDateTime;

//DTO used to transfer consumption information between different parts of the system
public record ConsumptionDTO(
        LocalDateTime date,
        double kwh,
        double kr,
        double min_kr
) {
}

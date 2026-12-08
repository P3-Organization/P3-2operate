package dk.aau.sw3.p32operate.presentation.dto;

public record RoomFrontendDTO (
    Integer roomId,
    String roomName,

    Double humidity,
    Double hoaHumidity,
    Double temperature,
    Double hoaTemperature
    ) {}

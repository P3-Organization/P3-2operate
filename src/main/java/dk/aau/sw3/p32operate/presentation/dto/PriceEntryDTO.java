package dk.aau.sw3.p32operate.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

public record PriceEntryDTO(
    double dkkPerKwh,
    double eurPerKwh,
    double exr,
    OffsetDateTime timeStart,
    OffsetDateTime timeEnd) {}

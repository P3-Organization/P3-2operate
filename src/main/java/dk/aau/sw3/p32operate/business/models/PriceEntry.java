package dk.aau.sw3.p32operate.business.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
//A record that represents the electricity price for a single time period, given in both DKK and EUR together with the exchange rate used
public record PriceEntry(
        //The price per kWh in Danish kroner (DKK)
        @JsonProperty("DKK_per_kWh") double dkkPerKwh,
        //The price per kWh in euro (EUR)
        @JsonProperty("EUR_per_kWh") double eurPerKwh,
        //The exchange rate between EUR and DKK that is used for the price conversion
        @JsonProperty("EXR") double exr,
        //The time at which the price period starts
        @JsonProperty("time_start") OffsetDateTime timeStart,
        //The time at which the price period ends
        @JsonProperty("time_end") OffsetDateTime timeEnd) {}
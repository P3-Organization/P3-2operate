package dk.aau.sw3.p32operate.presentation.dto;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public record ElectricityPriceDTO (
    ArrayList<PriceEntryDTO> priceEntries,
    LocalDate date
) { }

package dk.aau.sw3.p32operate.presentation.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.ElectricityPrice;
import dk.aau.sw3.p32operate.presentation.dto.PriceEntryDTO;

public interface IPriceEntryDTOMapper {
    PriceEntryDTO mapToPriceEntryDTO(ElectricityPrice electricityPrice);
}

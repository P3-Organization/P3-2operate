package dk.aau.sw3.p32operate.presentation.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;
import dk.aau.sw3.p32operate.presentation.dto.ElectricityPriceDTO;

public interface IElectricityPriceDTOMapper {
    ElectricityPriceDTO mapToElectricityPriceDTO(ElectricityPriceModel electricityPriceModel);
}

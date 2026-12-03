package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;
import dk.aau.sw3.p32operate.presentation.dto.ElectricityPriceDTO;
import dk.aau.sw3.p32operate.presentation.dto.PriceEntryDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IElectricityPriceDTOMapper;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IPriceEntryDTOMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ElectricityPriceDTOMapper implements IElectricityPriceDTOMapper {

    private final IPriceEntryDTOMapper priceEntryDTOMapper;

    public ElectricityPriceDTOMapper(IPriceEntryDTOMapper priceEntryDTOMapper) {
        this.priceEntryDTOMapper = priceEntryDTOMapper;
    }

    @Override
    public ElectricityPriceDTO mapToElectricityPriceDTO(ElectricityPriceModel electricityPriceModel) {
        ArrayList<PriceEntryDTO> priceEntryDTOs = new ArrayList<PriceEntryDTO>();
        for (var priceEntry : electricityPriceModel.getPriceEntries()) {
            priceEntryDTOs.add(priceEntryDTOMapper.mapToPriceEntryDTO(priceEntry));
        }
        return new ElectricityPriceDTO(
                priceEntryDTOs,
                electricityPriceModel.getDate()
        );
    }
}

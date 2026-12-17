package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.ElectricityPrice;
import dk.aau.sw3.p32operate.presentation.dto.PriceEntryDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IPriceEntryDTOMapper;
import org.springframework.stereotype.Component;

@Component
public class PriceEntryDTOMapper implements IPriceEntryDTOMapper {
    @Override
    public PriceEntryDTO mapToPriceEntryDTO(ElectricityPrice electricityPrice) {
        return new PriceEntryDTO(
                electricityPrice.dkkPerKwh(),
                electricityPrice.eurPerKwh(),
                electricityPrice.exr(),
                electricityPrice.timeStart(),
                electricityPrice.timeEnd()
        );
    }
}

package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.PriceEntry;
import dk.aau.sw3.p32operate.presentation.dto.PriceEntryDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IPriceEntryDTOMapper;
import org.springframework.stereotype.Component;

@Component
public class PriceEntryDTOMapper implements IPriceEntryDTOMapper {
    @Override
    public PriceEntryDTO mapToPriceEntryDTO(PriceEntry priceEntry) {
        return new PriceEntryDTO(
                priceEntry.dkkPerKwh(),
                priceEntry.eurPerKwh(),
                priceEntry.exr(),
                priceEntry.timeStart(),
                priceEntry.timeEnd()
        );
    }
}

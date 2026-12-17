package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;
import dk.aau.sw3.p32operate.business.models.ElectricityPrice;
import dk.aau.sw3.p32operate.dataAccess.repositories.IElectricityPriceRepository;
import dk.aau.sw3.p32operate.business.services.interfaces.IElectricityService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ElectricityService implements IElectricityService {

    private IElectricityPriceRepository electricityPriceRepository;

    public ElectricityService(IElectricityPriceRepository electricityPriceRepository) {
        this.electricityPriceRepository = electricityPriceRepository;
    }

    public ElectricityPriceModel getElectricityPricesFromDate(LocalDate date) {
        ElectricityPriceModel prices = new ElectricityPriceModel(date);
        List<ElectricityPrice> priceEntries = electricityPriceRepository.getElectricityPricesFromDate(date);
        if (priceEntries.isEmpty()) { return null; }
        prices.addElectricityPrices(priceEntries);
        return prices;
    }
}

package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.business.models.ElectricityPrice;

import java.time.LocalDate;
import java.util.List;

public interface IElectricityPriceRepository {
    List<ElectricityPrice> getElectricityPricesFromDate(LocalDate date);
}

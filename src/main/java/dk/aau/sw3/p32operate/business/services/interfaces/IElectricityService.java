package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;

import java.time.LocalDate;

public interface IElectricityService {
    public ElectricityPriceModel getElectricityPricesFromDate(LocalDate date);
}

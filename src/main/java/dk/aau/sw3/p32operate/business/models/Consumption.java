package dk.aau.sw3.p32operate.business.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
//A class that represents the energy consumption at a specific point in time, including the amount of energy used and the associated costs
public class Consumption {
    //The date and time of the consumption
    private LocalDateTime date;
    //The amount of energy consumed in kWh
    private double kwh;
    //The cost of the consumption in kroner
    private double kr;
    //The minimum possible cost of the consumption in kroner
    private double min_kr;
}

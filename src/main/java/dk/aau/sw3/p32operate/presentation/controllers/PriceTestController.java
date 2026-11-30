package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.services.ElectricityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
public class PriceTestController {

    // service used to retrieve electricity prices from external API
    private final ElectricityService electricityService;

    //constructor injection used to provide the ElectricityService dependency
    public PriceTestController(ElectricityService electricityService) {
        this.electricityService = electricityService;
    }

    //handles GET requests to the price endpoint
    @GetMapping("/price")
    public String price() {
        //creates a StringBuilder to collect the electricity prices as a text response
        StringBuilder s = new StringBuilder();
        //gets the current date and retrieves electricity prices
        LocalDate date = LocalDate.now();
        var prices = electricityService.getElectricityPricesFromDate(date);
        //checks if electricity prices are successfully retrieved
        if (prices != null) {
            //goes through each price entry and skips entries that are null
            for (var priceEntry : prices.getPriceEntries()) {
                if (priceEntry != null) {
                    //prints electricity prices in the console and adds it to the response
                    System.out.println("Time: " + priceEntry.timeStart() + " Price: " + priceEntry.dkkPerKwh() + "DKK");
                    s.append("Time: ").append(priceEntry.timeStart()).append(" Price: ").append(priceEntry.dkkPerKwh()).append("DKK\n");
                }
            }
        }
        //returns all retrieved prices as a string
        return s.toString();
    }
}

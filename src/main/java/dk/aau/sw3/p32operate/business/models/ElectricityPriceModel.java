package dk.aau.sw3.p32operate.business.models;

import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
//A class that holds the electricity prices for a single date as a list of PriceEntry objects
public class ElectricityPriceModel {
    //The list of price entries for the date this model represents
    private List<PriceEntry> priceEntries = new ArrayList<PriceEntry>();
    //The date that this model has prices for
    @Getter
    private LocalDate date; // Keep track of what date this object has prices for

    //Constructor that creates an empty model for the given date
    public ElectricityPriceModel(LocalDate date) {
        this.date = date;
    }

    //Adds the given price entries to the model, but only if no prices have been added yet. Otherwise a message is printed and the list is left unchanged
    public void addElectricityPrices(List<PriceEntry> list) {
        if (priceEntries.isEmpty()) {
            priceEntries.addAll(list);
        } else {
            System.out.println("This list already has electricity prices");
        }
    }
    //Returns the list of price entries for this model's date
    public List<PriceEntry> getPriceEntries() { return priceEntries; }

}

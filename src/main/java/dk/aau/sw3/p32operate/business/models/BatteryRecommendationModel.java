package dk.aau.sw3.p32operate.business.models;

import java.time.OffsetDateTime;

//A record that represents a recommendation for when to charge and use a battery, including the time periods, the duration and the average prices for charging and using
public record BatteryRecommendationModel(
        //The time at which the recommended charging period starts
        OffsetDateTime chargeStart,
        //The time at which the recommended charging period ends
        OffsetDateTime chargeEnd,
        //The time at which the recommended period for using the stored energy starts
        OffsetDateTime useStart,
        //The time at which the recommended period for using the stored energy ends
        OffsetDateTime useEnd,
        //The duration of the charging and usage periods in hours
        int durationHours,
        //The average price per kWh during the recommended charging period
        double averageChargePrice,
        //The average price per kWh during the recommended usage period
        double averageUsePrice
) {
    //Calculates the price difference per kWh by subtracting the average charging price from the average usage price. A positive value means that it is cheaper to charge than to use the energy directly
    public double priceDifferencePerKwh() {
        return averageUsePrice - averageChargePrice;
    }
}

package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.Battery;

public interface IBatteryService {
    Battery findBattery(int id);
    Battery findCustomPropertyBattery(int id, int batteryRecordsCount, int stateRecordsCount);

    void start(Battery battery);
    void start(int id);

    void stop(Battery battery);
    void stop(int id);

    void startCharging(Battery battery);
    void startCharging(int id);

    void stopCharging(Battery battery);
    void stopCharging(int id);

    void transitionFromChargingToDischarging(int id);
    void transitionFromDischargingToCharging(int id);
}

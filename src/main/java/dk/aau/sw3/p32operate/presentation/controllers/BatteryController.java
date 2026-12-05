package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.presentation.helpers.DoubleFormatter;
import io.micrometer.core.instrument.util.DoubleFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class BatteryController {

    private final IBatteryService batteryService;

    public BatteryController(IBatteryService batteryService) {
        this.batteryService = batteryService;
    }

    @GetMapping("/battery")
    public String getBattery(Model model) {
        Battery battery = batteryService.findBattery(14);

        double batteryCapacity = battery.getCapacity();
        double batteryPercentage = (battery.getLevel() / battery.getCapacity()) * 100;

        String batteryCapacityFormatted = DoubleFormatter.formatToTwoDecimals(batteryCapacity);
        String batteryPercentageFormatted = DoubleFormatter.formatToZeroDecimals(batteryPercentage);

        String batteryState = battery.getState().toString();

        model.addAttribute("batteryCapacity", batteryCapacityFormatted);
        model.addAttribute("batteryPercentage", batteryPercentageFormatted);
        model.addAttribute("batteryState", batteryState);

        return "battery";
    }

    @GetMapping("/startBattery")
    @ResponseBody
    public void message() {
        batteryService.start(14);
    }
    @GetMapping("/stopBattery")
    @ResponseBody
    public void stop() {
        batteryService.stop(14);
    }
    @GetMapping("/charge")
    @ResponseBody
    public void charge() {
        batteryService.startCharging(14);
    }
    @GetMapping("/stopCharge")
    @ResponseBody
    public void stopCharge() {
        batteryService.stopCharging(14);
    }

    @GetMapping("/transitionFromChargeToDischarge")
    @ResponseBody
    public void transitionFromChargeToDischarge() {
        batteryService.transitionFromChargingToDischarging(14);
    }

    @GetMapping("/transitionFromDischargeToCharge")
    @ResponseBody
    public void transitionFromDischargeToCharge() {
        batteryService.transitionFromDischargingToCharging(14);
    }
}

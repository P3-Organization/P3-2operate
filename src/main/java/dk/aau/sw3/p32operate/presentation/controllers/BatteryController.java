package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.presentation.helpers.DoubleFormatter;
import dk.aau.sw3.p32operate.presentation.helpers.IDoubleFormatter;
import io.micrometer.core.instrument.util.DoubleFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class BatteryController {

    private final IBatteryService batteryService;
    private final IDoubleFormatter doubleFormatter;

    public BatteryController(IBatteryService batteryService, IDoubleFormatter doubleFormatter) {
        this.batteryService = batteryService;
        this.doubleFormatter = doubleFormatter;
    }

    @GetMapping("/battery")
    public String getBattery(Model model) {
        Battery battery = batteryService.findBattery(14);

        double batteryCapacity = battery.getCapacity();
        double batteryPercentage = (battery.getLevel() / battery.getCapacity()) * 100;

        String batteryCapacityFormatted = doubleFormatter.formatToTwoDecimals(batteryCapacity);
        String batteryPercentageFormatted = doubleFormatter.formatToZeroDecimals(batteryPercentage);

        String batteryState = battery.getState().toString();

        model.addAttribute("batteryCapacity", batteryCapacityFormatted);
        model.addAttribute("batteryPercentage", batteryPercentageFormatted);
        model.addAttribute("batteryState", batteryState);

        return "battery";
    }

    @PostMapping("/startBattery")
    @ResponseBody
    public void message() {
        batteryService.start(14);
    }

    @PostMapping("/stopBattery")
    @ResponseBody
    public void stop() {
        batteryService.stop(14);
    }

    @PostMapping("/charge")
    @ResponseBody
    public void charge() {
        batteryService.startCharging(14);
    }

    @PostMapping("/stopCharge")
    @ResponseBody
    public void stopCharge() {
        batteryService.stopCharging(14);
    }

    @PostMapping("/transitionFromChargeToDischarge")
    @ResponseBody
    public void transitionFromChargeToDischarge() {
        batteryService.transitionFromChargingToDischarging(14);
    }

    @PostMapping("/transitionFromDischargeToCharge")
    @ResponseBody
    public void transitionFromDischargeToCharge() {
        batteryService.transitionFromDischargingToCharging(14);
    }
}

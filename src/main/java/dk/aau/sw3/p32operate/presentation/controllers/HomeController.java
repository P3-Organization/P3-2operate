package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.business.services.interfaces.IConsumptionService;
import dk.aau.sw3.p32operate.business.services.interfaces.IElectricityService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final IRoomService roomService;
    private final IConsumptionService consumptionService;
    private final IBatteryService batteryService;
    private final IElectricityService electricityService;

    public HomeController(
            IRoomService roomService,
            IConsumptionService consumptionService,
            IBatteryService batteryService,
            IElectricityService electricityService
    ) {
        this.roomService = roomService;
        this.consumptionService = consumptionService;
        this.batteryService = batteryService;
        this.electricityService = electricityService;
    }

    @GetMapping("/")
    public String index() {
        // get room data

        // get electricity price
        // get battery level
        // get electricity consumption
        // get notifications for current user



        return "index";
    }



}

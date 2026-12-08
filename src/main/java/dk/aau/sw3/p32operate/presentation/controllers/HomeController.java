package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.business.services.interfaces.IConsumptionService;
import dk.aau.sw3.p32operate.business.services.interfaces.IElectricityService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import dk.aau.sw3.p32operate.presentation.dto.ConsumptionDTO;
import dk.aau.sw3.p32operate.presentation.dto.ElectricityPriceDTO;
import dk.aau.sw3.p32operate.presentation.dto.PriceEntryDTO;
import dk.aau.sw3.p32operate.presentation.helpers.DoubleFormatter;
import dk.aau.sw3.p32operate.presentation.helpers.IDoubleFormatter;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IConsumptionDTOMapper;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IElectricityPriceDTOMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    private final IRoomService roomService;
    private final IConsumptionService consumptionService;
    private final IBatteryService batteryService;
    private final IElectricityService electricityService;
    private final IElectricityPriceDTOMapper electricityPriceDTOMapper;
    private final IConsumptionDTOMapper consumptionDTOMapper;
    private final IDoubleFormatter doubleFormatter;

    public HomeController(
            IRoomService roomService,
            IConsumptionService consumptionService,
            IBatteryService batteryService,
            IElectricityService electricityService,
            IElectricityPriceDTOMapper electricityPriceDTOMapper,
            IConsumptionDTOMapper consumptionDTOMapper,
            IDoubleFormatter doubleFormatter
    ) {
        this.roomService = roomService;
        this.consumptionService = consumptionService;
        this.batteryService = batteryService;
        this.electricityService = electricityService;
        this.electricityPriceDTOMapper = electricityPriceDTOMapper;
        this.consumptionDTOMapper = consumptionDTOMapper;
        this.doubleFormatter = doubleFormatter;
    }

    @GetMapping("/")
    public String index(Model model) {
        // get room data
        String averageTemp = getAverageTemperature();
        String averageHumidity = getAverageHumidity();

        model.addAttribute("averageTemperature", averageTemp);
        model.addAttribute("averageHumidity", averageHumidity);

        // get electricity price
        ElectricityPriceDTO electricityPriceDTO = electricityPriceDTOMapper.mapToElectricityPriceDTO(electricityService.getElectricityPricesFromDate(LocalDate.now()));
        Optional<PriceEntryDTO> currentPriceDTO = getCurrentHourPrice(electricityPriceDTO);

        if (currentPriceDTO.isPresent()) {
            String formattedElectricityPrice = doubleFormatter.formatToTwoDecimals(currentPriceDTO.get().dkkPerKwh());
            model.addAttribute("currentHourPriceDKK", formattedElectricityPrice);
        }
        else {
            model.addAttribute("currentHourPriceDKK", "N/A");
        }
        // get battery level
        double batteryLevel = batteryService.findCustomPropertyBattery(14, 1, 1).getLevel();
        String formattedBatteryLevel = doubleFormatter.formatToTwoDecimals(batteryLevel);

        model.addAttribute("batteryLevel", formattedBatteryLevel);


        // get latest electricity consumption
        List<ConsumptionDTO> consumptionDTOs = consumptionDTOMapper.mapToDTOList(consumptionService.getAll());
        ConsumptionDTO latestConsumptionDTO = consumptionDTOs.getLast();

        String formattedConsumption = doubleFormatter.formatToTwoDecimals(latestConsumptionDTO.kwh());
        model.addAttribute("consumptionInKwh", formattedConsumption);
        // get notifications for current user

        return "index";
    }


    public Optional<PriceEntryDTO> getCurrentHourPrice(ElectricityPriceDTO electricityPriceDTO) {
        OffsetDateTime now = OffsetDateTime.now();
        return electricityPriceDTO.priceEntries().stream()
                .filter(dto ->
                        !now.isAfter(dto.timeStart()) &&
                        now.isBefore(dto.timeEnd())
                )
                .findFirst();
    }

    String getAverageTemperature() {
        var allRooms = roomService.findAllRooms();
        double tempSum = 0.0;

        for (var room : allRooms) {
            Room r = roomService.findCustomOptionsRoom(room.getRoomId(), 1, 1);
            tempSum += r.getTemperature();
        }
        return doubleFormatter.formatToTwoDecimals(tempSum / allRooms.size());
    }

    String getAverageHumidity() {
        var allRooms = roomService.findAllRooms();
        double humiditySum = 0.0;

        for (var room : allRooms) {
            Room r = roomService.findCustomOptionsRoom(room.getRoomId(), 1, 1);
            humiditySum += r.getHumidity();
        }
        return doubleFormatter.formatToTwoDecimals(humiditySum / allRooms.size());
    }

}

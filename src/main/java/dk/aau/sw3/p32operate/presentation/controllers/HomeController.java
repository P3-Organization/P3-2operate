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

    public HomeController(
            IRoomService roomService,
            IConsumptionService consumptionService,
            IBatteryService batteryService,
            IElectricityService electricityService,
            IElectricityPriceDTOMapper electricityPriceDTOMapper,
            IConsumptionDTOMapper consumptionDTOMapper
    ) {
        this.roomService = roomService;
        this.consumptionService = consumptionService;
        this.batteryService = batteryService;
        this.electricityService = electricityService;
        this.electricityPriceDTOMapper = electricityPriceDTOMapper;
        this.consumptionDTOMapper = consumptionDTOMapper;
    }

    @GetMapping("/")
    public String index(Model model) {
        // get room data (Wait for Mikkel)
        var allRooms = roomService.findAllRooms();
        double tempSum = 0.0;
        double humiditySum = 0.0;

        for (var room : allRooms) {
            Room r = roomService.findCustomOptionsRoom(room.getRoomId(), 1, 1);
            tempSum += r.getTemperature();
            humiditySum += r.getHumidity();
        }
        String averageTemp = DoubleFormatter.formatToTwoDecimals(tempSum / allRooms.size());
        String averageHumidity = DoubleFormatter.formatToTwoDecimals(humiditySum / allRooms.size());

        model.addAttribute("averageTemperature", averageTemp);
        model.addAttribute("averageHumidity", averageHumidity);

        // get electricity price
        ElectricityPriceDTO electricityPriceDTO = electricityPriceDTOMapper.mapToElectricityPriceDTO(electricityService.getElectricityPricesFromDate(LocalDate.now()));
        Optional<PriceEntryDTO> currentPriceDTO = getCurrentHourPrice(electricityPriceDTO);



        if (currentPriceDTO.isPresent()) {
            String formattedElectricityPrice = DoubleFormatter.formatToTwoDecimals(currentPriceDTO.get().dkkPerKwh());
            model.addAttribute("currentHourPriceDKK", formattedElectricityPrice);
        }
        else
            model.addAttribute("currentHourPriceDKK", "N/A");


        // get battery level
        Battery battery = batteryService.findCustomPropertyBattery(14, 1, 1);
        double batteryLevel = battery.getLevel();

        String formattedBatteryLevel = DoubleFormatter.formatToTwoDecimals(batteryLevel);

        model.addAttribute("batteryLevel", batteryLevel);


        // get latest electricity consumption
        List<ConsumptionDTO> consumptionDTOs = consumptionDTOMapper.mapToDTOList(consumptionService.getAll());
        ConsumptionDTO latestConsumptionDTO = consumptionDTOs.getLast();

        String formattedConsumption = DoubleFormatter.formatToTwoDecimals(latestConsumptionDTO.kwh());
        model.addAttribute("consumptionInKwh", formattedConsumption);
        // get notifications for current user

        return "index";
    }


    public Optional<PriceEntryDTO> getCurrentHourPrice(ElectricityPriceDTO electricityPriceDTO) {
        OffsetDateTime now = OffsetDateTime.now();
        Optional<PriceEntryDTO> currentDTO = electricityPriceDTO.priceEntries().stream()
                .filter(dto ->
                        !now.isAfter(dto.timeStart()) &&
                        now.isBefore(dto.timeEnd())
                )
                .findFirst();
        return currentDTO;
    }



}

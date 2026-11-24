package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.services.interfaces.IConsumptionService;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import dk.aau.sw3.p32operate.presentation.mappers.ConsumptionDTOMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {
    private final IConsumptionService consumptionService;
    private final ConsumptionDTOMapper DTOMapper;
    private final IRoomRepository roomRepository;
    private final IActuatorRepository actuatorRepository;

    public Controller(IConsumptionService service, ConsumptionDTOMapper mapper, IRoomRepository repository, IActuatorRepository actuatorRepository){
        this.consumptionService = service;
        this.DTOMapper = mapper;
        this.roomRepository = repository;
        this.actuatorRepository = actuatorRepository;
    }

    @GetMapping("/2operate")
    public void message() {
        ActuatorEntity actuatorEntity = actuatorRepository.findById(14).get();
        if (actuatorEntity instanceof BatteryEntity battery) {
            System.out.println(battery.getCapacity());
        }
    }
}

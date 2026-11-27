package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.interfaces.IConsumptionService;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import dk.aau.sw3.p32operate.presentation.mappers.ConsumptionDTOMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class Controller {
    private final IConsumptionService consumptionService;
    private final ConsumptionDTOMapper DTOMapper;
    private final IRoomRepository roomRepository;
    private final IRoomMapper roomMapper;
    private final IActuatorRepository actuatorRepository;
    private final IActuatorMapper actuatorMapper;

    public Controller(IConsumptionService service, ConsumptionDTOMapper mapper, IRoomRepository repository, IActuatorRepository actuatorRepository, IActuatorMapper actuatorMapper, IRoomMapper roomMapper){
        this.consumptionService = service;
        this.DTOMapper = mapper;
        this.roomRepository = repository;
        this.actuatorRepository = actuatorRepository;
        this.actuatorMapper = actuatorMapper;
        this.roomMapper = roomMapper;
    }

    @GetMapping("/2operate")
    public void message() {
        ActuatorEntity actuatorEntity = actuatorRepository.findById(14).get();
        Battery battery = (Battery) actuatorMapper.mapEntityToActuator(actuatorEntity);
        battery.start();

        Optional<RoomEntity> roomEntity = roomRepository.findByRoomId(1);
        Room room = roomMapper.mapFromEntityToRoom(roomEntity.get());
        System.out.println(room.getRoomName());
        System.out.println(room.getRecords().getFirst().getTime());
        System.out.println(room.getRecords().getFirst().getHoaHumidity());
        Pump pump = room.getPump();
        pump.start();
        System.out.println(room.getTemperature());


    }
}

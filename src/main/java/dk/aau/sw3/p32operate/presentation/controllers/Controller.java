package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class Controller {
    private final IActuatorRepository actuatorRepository;
    private final IActuatorMapper actuatorMapper;
    private final IBatteryService batteryService;
    private final IRoomService roomService;
    private final IRoomRepository roomRepository;
    private final IRoomMapper roomMapper;

    public Controller(IActuatorRepository actuatorRepository,
                      IActuatorMapper actuatorMapper,
                      IBatteryService batteryService,
                      IRoomService roomService,
                      IRoomRepository roomRepository,
                      IRoomMapper roomMapper){
        this.actuatorRepository = actuatorRepository;
        this.actuatorMapper = actuatorMapper;
        this.batteryService = batteryService;
        this.roomService = roomService;
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
    }



    @GetMapping("/startPump")
    public void startPump() {
        roomService.startPump("Fjordstue");
    }
    @GetMapping("/stopPump")
    public void stopPump() {
        roomService.stopPump("Fjordstue");
    }
}

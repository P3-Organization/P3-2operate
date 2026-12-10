package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import dk.aau.sw3.p32operate.presentation.dto.RoomDTO;
import dk.aau.sw3.p32operate.presentation.dto.RoomFrontendDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IRoomDTOMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;

@Controller
public class RoomController {
    private final IRoomService roomService;
    private final IRoomDTOMapper roomDTOMapper;
    public RoomController(IRoomService roomService, IRoomDTOMapper roomDTOMapper){
        this.roomService = roomService;
        this.roomDTOMapper = roomDTOMapper;
    }

    @GetMapping(value = "/roomoverview")
    public String roomData(Model model) {
        List<Room> rooms = roomService.findAllRooms();
        List<RoomDTO> roomDTOS = new ArrayList<>();
        for(Room r : rooms){
            roomDTOS.add(roomDTOMapper.mapToRoomDTO(r));
        }
        model.addAttribute("rooms", roomDTOS);
        return "roomOverview";
    }

    @GetMapping(value = "/dataoverview/{roomName}")
    public String roomData(@PathVariable("roomName") int roomId , Model model) {
        Room room = roomService.findRoom(roomId);
        RoomDTO roomDTO = roomDTOMapper.mapToRoomDTO(room);
        model.addAttribute("roomName", roomDTO.roomName());
        model.addAttribute("roomId", roomDTO.roomId());
        model.addAttribute("humidity", roomDTO.humidity());
        model.addAttribute("hoaHumidity", roomDTO.hoaHumidity());
        model.addAttribute("temperature", roomDTO.temperature());
        model.addAttribute("hoaTemperature", roomDTO.hoaTemperature());
        model.addAttribute("recordings", roomDTO.roomRecordDTOS());
        model.addAttribute("actuatorState", roomDTO.actuatorState());


        System.out.println(room.getRecords().size());

        return "dataOverview";
    }

    @ResponseBody
    @GetMapping("api/v1/rooms/measurements")
    public List<RoomFrontendDTO> getLatestMeasurements() {
        return roomDTOMapper.mapToRoomFrontendDTOList(roomService.findLatestMeasurementsFromAllRooms());
    }

    @PostMapping("api/v1/rooms/{roomId}/pump/start")
    public ResponseEntity<Void> startPump(@PathVariable int roomId) {
        Room room = roomService.findRoom(roomId);
        roomService.startPump(room);
        System.out.println("STARTED");
        return ResponseEntity.ok().build();
    }

    @PostMapping("api/v1/rooms/{roomId}/pump/stop")
    public ResponseEntity<Void> stopPump(@PathVariable int roomId) {
        Room room = roomService.findRoom(roomId);
        roomService.stopPump(room);
        return ResponseEntity.ok().build();
    }
}

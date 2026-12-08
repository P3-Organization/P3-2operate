package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorCantStart;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.RoomNotFoundException;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IRoomMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRecordRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IStateRecordRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService implements IRoomService {
    private final IRoomRepository roomRepository;
    private final IRoomMapper roomMapper;
    private final IActuatorMapper actuatorMapper;
    private final IActuatorRepository actuatorRepository;
    private final IStateRecordMapper stateRecordMapper;
    private final IStateRecordRepository stateRecordRepository;
    private final RestClient actuatorClient;
    private final IRoomRecordRepository roomRecordRepository;
    private final int STANDARD_STATE_RECORD_AMOUNT = 30;

    private final int WEEKLY_RECORD_INSERTS=2016;

    public RoomService(IRoomRepository roomRepository,
                       IRoomMapper roomMapper,
                       IActuatorMapper actuatorMapper,
                       IActuatorRepository actuatorRepository,
                       IStateRecordMapper stateRecordMapper,
                       IStateRecordRepository stateRecordRepository,
                       @Qualifier("actuatorApi") RestClient actuatorClient,
                       IRoomRecordRepository roomRecordRepository)
    {
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
        this.actuatorMapper = actuatorMapper;
        this.actuatorRepository = actuatorRepository;
        this.stateRecordMapper = stateRecordMapper;
        this.stateRecordRepository = stateRecordRepository;
        this.actuatorClient = actuatorClient;
        this.roomRecordRepository = roomRecordRepository;
    }

    @Override
    @Transactional
    public void startPump(String roomName){
        startPump(this.findRoom(roomName));
    }

    @Override
    @Transactional
    public void startPump(Room room){
        Pump pump = room.getPump();
        ActuatorState prevState = pump.getState();
        if(prevState==ActuatorState.ACTIVE){
            throw new InvalidActuatorStateException(pump.getId());
        }
        pump.start();
        RoomEntity roomEntity = roomMapper.mapFromRoomToEntity(room);
        ActuatorEntity pumpEntity = actuatorMapper.mapActuatorToEntity(pump,roomEntity);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(pump.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(pump);
        ActuatorEntity savedEntity = actuatorRepository.save(pumpEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/pumps/%d/start",pump.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new ActuatorCantStart(pump.getId());
        }).toBodilessEntity();
    }

    @Override
    @Transactional
    public void stopPump(String roomName) {
        stopPump(this.findRoom(roomName));
    }

    @Override
    public List<Room> findAllRooms() {
        List<Room> rooms = new ArrayList<>();
        List<RoomEntity> roomEntities = roomRepository.findAll();
        for(RoomEntity re : roomEntities){
            rooms.add(roomMapper.mapFromEntityToRoom(re, new ArrayList<>(), new ArrayList<>()));
        }
        return rooms;
    }

    @Override
    @Transactional
    public void stopPump(Room room) {
        Pump pump = room.getPump();
        ActuatorState prevState = pump.getState();
        if(prevState==ActuatorState.IDLE){
            throw new InvalidActuatorStateException(pump.getId());
        }
        pump.stop();
        RoomEntity roomEntity = roomMapper.mapFromRoomToEntity(room);
        ActuatorEntity pumpEntity = actuatorMapper.mapActuatorToEntity(pump, roomEntity);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(pump.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(pump);
        ActuatorEntity savedEntity = actuatorRepository.save(pumpEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/pumps/%d/stop",pump.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new HttpServerErrorException(response.getStatusCode());
        }).toBodilessEntity();
    }

    @Override
    public Room findRoom(int id) {
        return findCustomOptionsRoom(id, WEEKLY_RECORD_INSERTS, STANDARD_STATE_RECORD_AMOUNT);
    }

    @Override
    public Room findRoom(String roomName) {
        return findCustomOptionsRoom(roomName, WEEKLY_RECORD_INSERTS, STANDARD_STATE_RECORD_AMOUNT);
    }

    @Override
    public Room findCustomOptionsRoom(String roomName, int roomRecordsCount, int stateRecordsCount) {
        Optional<RoomEntity> roomEntity = roomRepository.findByRoomName(roomName);
        if(roomEntity.isEmpty()){
            throw new RoomNotFoundException("The room with name "+roomName+" was not found");
        }
        List<RoomRecordEntity> roomRecordEntities = null;
        List<StateRecordEntity> stateRecordEntities = null;
        if(roomRecordsCount > 0){
            PageRequest roomRecordPageRequest = PageRequest.of(0, roomRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            roomRecordEntities = roomRecordRepository.findByRoomRoomId(roomEntity.get().getRoomId() , roomRecordPageRequest);
        }
        if(stateRecordsCount > 0){
            PageRequest stateRecordPageRequest = PageRequest.of(0, stateRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            stateRecordEntities = stateRecordRepository.findByActuatorId(roomEntity.get().getPump().getId(), stateRecordPageRequest);
        }
        return roomMapper.mapFromEntityToRoom(roomEntity.get(), roomRecordEntities, stateRecordEntities);
    }

    @Override
    public Room findCustomOptionsRoom(int id, int roomRecordsCount, int stateRecordsCount) {
        Optional<RoomEntity> roomEntity = roomRepository.findByRoomId(id);
        if(roomEntity.isEmpty()){
            throw new RoomNotFoundException("The room with id "+id+" was not found");
        }
        List<RoomRecordEntity> roomRecordEntities = null;
        List<StateRecordEntity> stateRecordEntities = null;
        if(roomRecordsCount > 0){
            PageRequest roomRecordPageRequest = PageRequest.of(0, roomRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            roomRecordEntities = roomRecordRepository.findByRoomRoomId(roomEntity.get().getRoomId() , roomRecordPageRequest);
        }
        if(stateRecordsCount > 0){
            PageRequest stateRecordPageRequest = PageRequest.of(0, stateRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            stateRecordEntities = stateRecordRepository.findByActuatorId(roomEntity.get().getPump().getId(), stateRecordPageRequest);
        }
        return roomMapper.mapFromEntityToRoom(roomEntity.get(), roomRecordEntities, stateRecordEntities);
    }

    public List<Room> findLatestMeasurementsFromAllRooms() {
        List<Room> emptyRooms = findAllRooms();
        List<Room> allRooms = new ArrayList<>();
        for (Room room : emptyRooms) {
            allRooms.add(findCustomOptionsRoom(room.getRoomId(), 1, 1));
        }
        return allRooms;
    }
}

package dk.aau.sw3.p32operate.business.services;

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
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IStateRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RoomService implements IRoomService {
    private final IRoomRepository roomRepository;
    private final IRoomMapper roomMapper;
    private final IActuatorMapper actuatorMapper;
    private final IActuatorRepository actuatorRepository;
    private final IStateRecordMapper stateRecordMapper;
    private final IStateRecordRepository stateRecordRepository;

    public RoomService(IRoomRepository roomRepository,
                       IRoomMapper roomMapper,
                       IActuatorMapper actuatorMapper,
                       IActuatorRepository actuatorRepository,
                       IStateRecordMapper stateRecordMapper,
                       IStateRecordRepository stateRecordRepository)
    {
        this.roomRepository = roomRepository;
        this.roomMapper = roomMapper;
        this.actuatorMapper = actuatorMapper;
        this.actuatorRepository = actuatorRepository;
        this.stateRecordMapper = stateRecordMapper;
        this.stateRecordRepository = stateRecordRepository;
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
    }

    @Override
    @Transactional
    public void stopPump(String roomName) {
        stopPump(this.findRoom(roomName));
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
    }

    @Override
    public Room findRoom(int id) {
        Optional<RoomEntity> roomEntity = roomRepository.findByRoomId(id);
        if(roomEntity.isEmpty()){
            throw new RoomNotFoundException("The room with id "+id+" was not found");
        }
        return roomMapper.mapFromEntityToRoom(roomEntity.get());
    }

    @Override
    public Room findRoom(String roomName) {
        Optional<RoomEntity> roomEntity = roomRepository.findByRoomName(roomName);
        if(roomEntity.isEmpty()){
            throw new RoomNotFoundException("The room with name "+roomName+" was not found");
        }
        return roomMapper.mapFromEntityToRoom(roomEntity.get());
    }
}

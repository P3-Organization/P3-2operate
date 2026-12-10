package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorCantStart;
import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IBatteryRecordRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IStateRecordRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatusCode;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

/*
* TEST ALL THE EXCEPTIONS IN SERVICES
*/
@Service
public class BatteryService implements IBatteryService {
    private final IActuatorMapper actuatorMapper;
    private final IActuatorRepository actuatorRepository;
    private final IStateRecordMapper stateRecordMapper;
    private final IStateRecordRepository stateRecordRepository;
    private final IBatteryRecordRepository batteryRecordRepository;
    private final RestClient actuatorClient;

    private final int WEEKLY_RECORD_INSERTS = 2016;
    private final int STANDARD_STATE_RECORD_AMOUNT = 30;

    public BatteryService(
            IActuatorMapper actuatorMapper,
            IActuatorRepository actuatorRepository,
            IStateRecordMapper stateRecordMapper,
            IStateRecordRepository stateRecordRepository,
            @Qualifier("actuatorApi") RestClient actuatorClient,
            IBatteryRecordRepository batteryRecordRepository){
        this.actuatorMapper = actuatorMapper;
        this.actuatorRepository = actuatorRepository;
        this.stateRecordMapper = stateRecordMapper;
        this.stateRecordRepository = stateRecordRepository;
        this.actuatorClient = actuatorClient;
        this.batteryRecordRepository = batteryRecordRepository;
    }

    @Override
    public Battery findCustomPropertyBattery(int id, int batteryRecordsCount, int stateRecordsCount) {
        Optional<ActuatorEntity> actuatorEntity = actuatorRepository.findById(id);
        if(actuatorEntity.isEmpty()){
            throw new ActuatorNotFoundException(id);
        }
        if(!(actuatorEntity.get().getType() == ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
        }
        List<BatteryRecordEntity> batteryRecordEntities = null;
        List<StateRecordEntity> stateRecordEntities = null;
        if(!(batteryRecordsCount==0)){
            PageRequest batteryRecordPageRequest = PageRequest.of(0, batteryRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            batteryRecordEntities = batteryRecordRepository.findByBatteryId(actuatorEntity.get().getId(), batteryRecordPageRequest);
        }
        if(!(stateRecordsCount==0)){
            PageRequest stateRecordPageRequest = PageRequest.of(0, stateRecordsCount, Sort.by(Sort.Direction.DESC, "time"));
            stateRecordEntities = stateRecordRepository.findByActuatorId(actuatorEntity.get().getId(),stateRecordPageRequest);
        }
        Actuator actuator = actuatorMapper.mapEntityToActuator(actuatorEntity.get(), batteryRecordEntities, stateRecordEntities);
        return (Battery) actuator;
    }

    @Override
    public Battery findBattery(int id){
        return findCustomPropertyBattery(id, WEEKLY_RECORD_INSERTS, STANDARD_STATE_RECORD_AMOUNT);
    }
    @Override
    @Transactional
    public void start(Battery battery) {
        this.start(battery.getId());
    }

    @Override
    @Transactional
    public void start(int id) {
        Battery battery = findCustomPropertyBattery(id,1,0);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.BATTERY_CHARGING || prevState==ActuatorState.ACTIVE ){
            throw new InvalidActuatorStateException(id);
        }
        if(!(battery.getActuatorType()== ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
        }
        if(battery.getLevel() <= 0){
            throw new InvalidActuatorStateException(id);
        }
        battery.start();
        ActuatorEntity batteryEntity = actuatorMapper.mapActuatorToEntity(battery);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(battery.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(battery);
        ActuatorEntity savedEntity = actuatorRepository.save(batteryEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/batteries/%d/discharge",battery.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new ActuatorCantStart(battery.getId());
        }).toBodilessEntity();
    }

    @Override
    @Transactional
    public void stop(Battery battery) {
        this.stop(battery.getId());
    }

    @Override
    @Transactional
    public void stop(int id) {
        Battery battery = findCustomPropertyBattery(id,1,0);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.IDLE || prevState==ActuatorState.BATTERY_CHARGING){
            throw new InvalidActuatorStateException(id);
        }
        if(!(battery.getActuatorType()== ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
        }
        battery.stop();
        ActuatorEntity batteryEntity = actuatorMapper.mapActuatorToEntity(battery);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(battery.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(battery);
        ActuatorEntity savedEntity = actuatorRepository.save(batteryEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/batteries/%d/stop",battery.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new ActuatorCantStart(battery.getId());
        }).toBodilessEntity();
    }

    @Override
    @Transactional
    public void startCharging(Battery battery) {
        this.startCharging(battery.getId());
    }

    @Override
    @Transactional
    public void startCharging(int id) {
        Battery battery = findCustomPropertyBattery(id,1,0);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.ACTIVE || prevState==ActuatorState.BATTERY_CHARGING){
            throw new InvalidActuatorStateException(id);
        }
        if(!(battery.getActuatorType()== ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
        }
        battery.startCharge();
        ActuatorEntity batteryEntity = actuatorMapper.mapActuatorToEntity(battery);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(battery.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(battery);
        ActuatorEntity savedEntity = actuatorRepository.save(batteryEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/batteries/%d/charge",battery.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new ActuatorCantStart(battery.getId());
        }).toBodilessEntity();
    }

    @Override
    @Transactional
    public void stopCharging(Battery battery) {
        this.stopCharging(battery.getId());
    }

    @Override
    @Transactional
    public void stopCharging(int id) {
        Battery battery = findCustomPropertyBattery(id,1,0);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.ACTIVE || prevState==ActuatorState.IDLE){
            throw new InvalidActuatorStateException(id);
        }
        if(!(battery.getActuatorType()== ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
        }
        battery.stopCharge();
        ActuatorEntity batteryEntity = actuatorMapper.mapActuatorToEntity(battery);
        StateRecord stateRecord = new StateRecord();
        stateRecord.setNewState(battery.getState());
        stateRecord.setPreviousState(prevState);
        stateRecord.setActuator(battery);
        ActuatorEntity savedEntity = actuatorRepository.save(batteryEntity);
        StateRecordEntity stateRecordEntity = stateRecordMapper.mapFromStateRecordToEntity(stateRecord, savedEntity);
        stateRecordRepository.save(stateRecordEntity);
        String uri = String.format("/batteries/%d/stop",battery.getId());
        actuatorClient.post().uri(uri).retrieve().onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
            throw new ActuatorCantStart(battery.getId());
        }).toBodilessEntity();
    }

    @Override
    @Transactional
    public void transitionFromChargingToDischarging(int id) {
        stopCharging(id);
        start(id);
    }

    @Override
    @Transactional
    public void transitionFromDischargingToCharging(int id) {
        stop(id);
        startCharging(id);
    }
}

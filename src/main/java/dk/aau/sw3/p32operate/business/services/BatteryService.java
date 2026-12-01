package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IStateRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.models.StateRecord;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IStateRecordRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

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

    public BatteryService(IActuatorMapper actuatorMapper, IActuatorRepository actuatorRepository, IStateRecordMapper stateRecordMapper, IStateRecordRepository stateRecordRepository){
        this.actuatorMapper = actuatorMapper;
        this.actuatorRepository = actuatorRepository;
        this.stateRecordMapper = stateRecordMapper;
        this.stateRecordRepository = stateRecordRepository;
    }

    @Override
    public Battery getBattery(int id){
        Optional<ActuatorEntity> actuatorEntity = actuatorRepository.findById(id);
        if(actuatorEntity.isEmpty()){
            throw new ActuatorNotFoundException(id);
        }
        Actuator actuator = actuatorMapper.mapEntityToActuator(actuatorEntity.get());
        if(!(actuator instanceof Battery)){
            throw new InvalidActuatorTypeException(id);
        }
        return (Battery) actuator;
    }
    @Override
    @Transactional
    public void start(Battery battery) {
        this.start(battery.getId());
    }

    @Override
    @Transactional
    public void start(int id) {
        Battery battery = getBattery(id);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.BATTERY_CHARGING || prevState==ActuatorState.ACTIVE ){
            throw new InvalidActuatorStateException(id);
        }
        if(!(battery.getActuatorType()== ActuatorType.BATTERY)){
            throw new InvalidActuatorTypeException(id);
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
    }

    @Override
    @Transactional
    public void stop(Battery battery) {
        this.stop(battery.getId());
    }

    @Override
    @Transactional
    public void stop(int id) {
        Battery battery = getBattery(id);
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
    }

    @Override
    @Transactional
    public void startCharging(Battery battery) {
        this.startCharging(battery.getId());
    }

    @Override
    @Transactional
    public void startCharging(int id) {
        Battery battery = getBattery(id);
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
    }

    @Override
    @Transactional
    public void stopCharging(Battery battery) {
        this.stopCharging(battery.getId());
    }

    @Override
    @Transactional
    public void stopCharging(int id) {
        Battery battery = getBattery(id);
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
    }
}

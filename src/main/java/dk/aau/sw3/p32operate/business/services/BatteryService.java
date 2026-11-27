package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.exceptions.ActuatorNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorStateException;
import dk.aau.sw3.p32operate.business.exceptions.InvalidActuatorTypeException;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.business.services.interfaces.IBatteryService;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IActuatorRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

/*
* TEST ALL THE EXCEPTIONS IN SERVICES
*/
@Service
public class BatteryService implements IBatteryService {
    private final IActuatorMapper actuatorMapper;
    private final IActuatorRepository actuatorRepository;

    public BatteryService(IActuatorMapper actuatorMapper, IActuatorRepository actuatorRepository){
        this.actuatorMapper = actuatorMapper;
        this.actuatorRepository = actuatorRepository;
    }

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
    public void start(int id) {
        Battery battery = getBattery(id);
        ActuatorState prevState = battery.getState();
        if(prevState==ActuatorState.BATTERY_CHARGING || prevState==ActuatorState.ACTIVE ){
            throw  new InvalidActuatorStateException(id);
        }
        battery.start();

    }

    @Override
    public void stop(int id) {

    }
}

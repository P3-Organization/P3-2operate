package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IActuatorMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.Pump;
import dk.aau.sw3.p32operate.business.models.interfaces.Actuator;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.PumpEntity;
import org.springframework.stereotype.Component;

@Component
public class ActuatorMapper implements IActuatorMapper {
    @Override
    public Actuator mapEntityToActuator(ActuatorEntity actuatorEntity) {
        if(actuatorEntity instanceof BatteryEntity){
            return new Battery(actuatorEntity.getState(), ((BatteryEntity) actuatorEntity).getLevel(), ((BatteryEntity) actuatorEntity).getCapacity());
        }else  if(actuatorEntity instanceof PumpEntity){
            return new Pump(actuatorEntity.getState());
        }
        return null;
    }
}

package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.interfaces.Actuator;
import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;

import java.util.Optional;

//Maps an actuator entity to an actuator model (pump or battery)
public interface IActuatorMapper {
    Actuator mapEntityToActuator(ActuatorEntity e);
}

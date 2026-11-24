package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.ActuatorEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.ConsumptionEntity;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface IActuatorRepository extends Repository<ActuatorEntity, Integer> {
    Optional<ActuatorEntity> findById(Integer id);

    void save (ActuatorEntity entity);
    void delete (ActuatorEntity entity);
}

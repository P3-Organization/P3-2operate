package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface IStateRecordRepository extends Repository<StateRecordEntity, Integer> {
    Optional<StateRecordEntity> findById(Integer id);

    void save(StateRecordEntity e);
}

package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.StateRecordEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface IStateRecordRepository extends Repository<StateRecordEntity, Integer> {
    Optional<StateRecordEntity> findById(Integer id);
    List<StateRecordEntity> findByActuatorId(int roomId, Pageable pageable);

    void save(StateRecordEntity e);
}

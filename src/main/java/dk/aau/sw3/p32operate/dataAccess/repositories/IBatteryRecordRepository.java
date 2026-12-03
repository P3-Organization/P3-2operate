package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface IBatteryRecordRepository extends Repository<BatteryRecordEntity, Integer> {
    Optional<BatteryRecordEntity> findById(int id);
    List<BatteryRecordEntity> findByBatteryId(int id,  Pageable pageable);

    BatteryRecordEntity save(BatteryRecordEntity batteryRecordEntity);
}

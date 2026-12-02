package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;

import java.util.List;

public interface IBatteryRecordMapper {
    BatteryRecord mapFromEntityToBatteryRecord(BatteryRecordEntity batteryRecordEntity, Battery battery);
    List<BatteryRecord> mapFromMultipleEntitiesToBatteryRecords(List<BatteryRecordEntity> batteryRecordEntities, Battery battery);

    BatteryRecordEntity mapFromBatteryRecordToEntity(BatteryRecord batteryRecord, BatteryEntity batteryEntity);
    List<BatteryRecordEntity> mapFromMultipleBatteryRecordsToEntities(List<BatteryRecord> batteryRecords, BatteryEntity batteryEntity);
}

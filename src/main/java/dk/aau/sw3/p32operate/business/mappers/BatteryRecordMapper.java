package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IBatteryRecordMapper;
import dk.aau.sw3.p32operate.business.models.Battery;
import dk.aau.sw3.p32operate.business.models.BatteryRecord;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.BatteryRecordEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BatteryRecordMapper implements IBatteryRecordMapper {
    @Override
    public BatteryRecord mapFromEntityToBatteryRecord(BatteryRecordEntity batteryRecordEntity, Battery battery) {
        return new BatteryRecord(
                batteryRecordEntity.getId(),
                batteryRecordEntity.getTime(),
                batteryRecordEntity.getLevel(),
                battery
        );
    }

    @Override
    public List<BatteryRecord> mapFromMultipleEntitiesToBatteryRecords(List<BatteryRecordEntity> batteryRecordEntities, Battery battery) {
        if(batteryRecordEntities == null){
            return new ArrayList<>();
        }
        List<BatteryRecord> batteryRecords = new ArrayList<>();
        for(BatteryRecordEntity batteryRecordEntity : batteryRecordEntities){
            batteryRecords.add(this.mapFromEntityToBatteryRecord(batteryRecordEntity, battery));
        }
        return batteryRecords;
    }

    @Override
    public BatteryRecordEntity mapFromBatteryRecordToEntity(BatteryRecord batteryRecord, BatteryEntity batteryEntity) {
        return new BatteryRecordEntity(
                batteryRecord.getId(),
                batteryRecord.getTime(),
                batteryRecord.getLevel(),
                batteryEntity
        );
    }

    @Override
    public List<BatteryRecordEntity> mapFromMultipleBatteryRecordsToEntities(List<BatteryRecord> batteryRecords, BatteryEntity batteryEntity) {
        if(batteryRecords == null){
            return new ArrayList<>();
        }
        List<BatteryRecordEntity> batteryRecordEntities = new ArrayList<>();
        for(BatteryRecord batteryRecord : batteryRecords){
            batteryRecordEntities.add(this.mapFromBatteryRecordToEntity(batteryRecord, batteryEntity));
        }
        return batteryRecordEntities;
    }
}

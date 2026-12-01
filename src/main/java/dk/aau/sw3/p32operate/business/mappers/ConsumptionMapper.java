package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.IConsumptionMapper;
import dk.aau.sw3.p32operate.business.models.Consumption;
import dk.aau.sw3.p32operate.dataAccess.entities.ConsumptionEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
//A mapper class that converts ConsumptionEntity objects from the data access layer into Consumption models used in the business layer
public class ConsumptionMapper implements IConsumptionMapper {

    //Maps a single ConsumptionEntity to a Consumption model by copying its date, kWh, price in kroner and minimum total price in kroner
    @Override
    public Consumption mapToConsumption(ConsumptionEntity entity){
        return new Consumption(entity.getDate(), entity.getKwh(), entity.getKr(), entity.getMin_kr_total());
    }

    //Maps a list of ConsumptionEntity objects to a list of Consumption models by mapping each entity individually
    @Override
    public List<Consumption> mapToConsumptionList(List<ConsumptionEntity> entities){
        List<Consumption> consumptions = new ArrayList<>();
        for(ConsumptionEntity e : entities){
            consumptions.add(mapToConsumption(e));
        }
        return consumptions;
    }
}

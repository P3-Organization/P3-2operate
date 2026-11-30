package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.Consumption;
import dk.aau.sw3.p32operate.presentation.dto.ConsumptionDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.IConsumptionDTOMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ConsumptionDTOMapper implements IConsumptionDTOMapper {

    //converts a single consumption model into a ConsumptionDTO
    @Override
    public ConsumptionDTO mapToDTO(Consumption consumption){
        return new ConsumptionDTO(consumption.getDate(), consumption.getKwh(), consumption.getKr(), consumption.getMin_kr());
    }
    //converts a list of consumption models into a list of consumption DTO's
    @Override
    public List<ConsumptionDTO> mapToDTOList(List<Consumption> consumptions){
        List<ConsumptionDTO> consumptionDTOS = new ArrayList<>();
        for(Consumption c : consumptions){
            consumptionDTOS.add(mapToDTO(c));
        }
        return consumptionDTOS;
    }
}

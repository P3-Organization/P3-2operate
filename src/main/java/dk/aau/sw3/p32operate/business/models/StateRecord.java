package dk.aau.sw3.p32operate.business.models;

import dk.aau.sw3.p32operate.business.models.Abstract.Actuator;
import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StateRecord {
    private Integer id;
    private Actuator actuator;
    private ActuatorState previousState;
    private LocalDateTime time;
    private ActuatorState newState;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StateRecord that = (StateRecord) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

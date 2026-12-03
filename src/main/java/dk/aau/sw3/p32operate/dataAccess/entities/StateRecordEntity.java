package dk.aau.sw3.p32operate.dataAccess.entities;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "state_records")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StateRecordEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actuator_id", nullable = false)
    private ActuatorEntity actuator;

    @Column(name = "previous_state")
    @Enumerated(EnumType.STRING)
    private ActuatorState previousState;

    @Column(name = "time")
    private LocalDateTime time;

    @Column(name = "new_state")
    @Enumerated(EnumType.STRING)
    private ActuatorState newState;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        StateRecordEntity that = (StateRecordEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @PrePersist
    public void setTime(){
        if(this.time == null){
            this.time = LocalDateTime.now();
        }
    }
}

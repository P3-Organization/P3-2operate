package dk.aau.sw3.p32operate.dataAccess.entities;

import dk.aau.sw3.p32operate.common.enums.ActuatorState;
import dk.aau.sw3.p32operate.common.enums.ActuatorType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "actuators")
@Inheritance(strategy = InheritanceType.JOINED)
public class ActuatorEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ActuatorType type;

    @Column(name = "state")
    @Enumerated(EnumType.STRING)
    private ActuatorState state;

    @OneToMany(mappedBy = "actuator")
    @OrderBy("time DESC")
    private List<StateRecordEntity> stateRecords;
}

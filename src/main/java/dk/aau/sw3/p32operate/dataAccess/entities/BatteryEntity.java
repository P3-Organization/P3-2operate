package dk.aau.sw3.p32operate.dataAccess.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "batteries")
@NoArgsConstructor
@Getter
@Setter
public class BatteryEntity extends ActuatorEntity{

    @Column(name = "capacity")
    private double capacity;

    @Column(name = "level")
    private double level;
}

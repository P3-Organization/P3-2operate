package dk.aau.sw3.p32operate.dataAccess.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Entity
@Table(name = "batteries")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BatteryEntity extends ActuatorEntity{

    @Column(name = "capacity")
    private double capacity;

    @OneToMany(mappedBy = "battery")
    @OrderBy("time DESC")
    private List<BatteryRecordEntity> batteryRecordEntities;
}

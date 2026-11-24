package dk.aau.sw3.p32operate.dataAccess.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pumps")
@NoArgsConstructor
@Getter
@Setter
public class PumpEntity extends ActuatorEntity{

    @OneToOne
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity room;

}

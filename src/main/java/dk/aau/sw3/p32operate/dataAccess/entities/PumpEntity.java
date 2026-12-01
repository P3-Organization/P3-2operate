package dk.aau.sw3.p32operate.dataAccess.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "pumps")
@NoArgsConstructor
@Getter
@Setter
public class PumpEntity extends ActuatorEntity{

    @OneToOne
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity room;


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PumpEntity that = (PumpEntity) o;
        return Objects.equals(getId(), that.getId());
    }
    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}

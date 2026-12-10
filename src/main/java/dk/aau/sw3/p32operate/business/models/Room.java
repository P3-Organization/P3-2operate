package dk.aau.sw3.p32operate.business.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Room {
    private Integer roomId;
    private String roomName;

    private Double humidity;
    private Double hoaHumidity;
    private Double temperature;
    private Double hoaTemperature;

    private Pump pump;
    private List<RoomRecord> records;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Room room = (Room) o;
        return Objects.equals(roomId, room.roomId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(roomId);
    }
}

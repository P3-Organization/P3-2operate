package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;

public interface IRoomService {
    Room findRoom(String roomName);
    Room findRoom(int id);

    void startPump(String roomName);
    void startPump(Room room);

    void stopPump(String roomName);
    void stopPump(Room room);
}

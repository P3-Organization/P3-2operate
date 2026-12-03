package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;

public interface IRoomService {
    Room findRoom(String roomName);
    Room findRoom(int id);

    Room findCustomOptionsRoom(String roomName, int roomRecordsCount, int stateRecordsCount);
    Room findCustomOptionsRoom(int id, int roomRecordsCount, int stateRecordsCount);

    void startPump(String roomName);
    void startPump(Room room);

    void stopPump(String roomName);
    void stopPump(Room room);
}

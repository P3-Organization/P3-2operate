package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.Room;

import java.util.List;

public interface IRoomService {
    Room findRoom(String roomName);
    Room findRoom(int id);

    Room findCustomOptionsRoom(String roomName, int roomRecordsCount, int stateRecordsCount);
    Room findCustomOptionsRoom(int id, int roomRecordsCount, int stateRecordsCount);

    List<Room> findLatestMeasurementsFromAllRooms();

    List<Room> findAllRooms();

    void startPump(String roomName);
    void startPump(Room room);

    void stopPump(String roomName);
    void stopPump(Room room);
}

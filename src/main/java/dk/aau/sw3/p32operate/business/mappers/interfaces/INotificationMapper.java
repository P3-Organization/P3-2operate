package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;

import java.util.List;

public interface INotificationMapper {

    Notification mapFromEntityToNotification(
            NotificationEntity entity
    );

    List<Notification> mapFromMultipleEntitiesToNotifications(
            List<NotificationEntity> entities
    );

    NotificationEntity mapFromNotificationToEntity(
            Notification notification,
            RoomEntity roomEntity
    );
}

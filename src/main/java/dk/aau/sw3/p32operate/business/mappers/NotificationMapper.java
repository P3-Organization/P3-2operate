package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.INotificationMapper;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class NotificationMapper implements INotificationMapper {

    @Override
    public Notification mapFromEntityToNotification(
            NotificationEntity entity
    ) {

        Integer roomId = null;

        if (entity.getRoom() != null) {
            roomId = entity.getRoom().getRoomId();
        }

        return new Notification(
                entity.getId(),
                roomId,
                entity.getTitle(),
                entity.getMessage(),
                entity.getType(),
                entity.getCreatedAt()
        );
    }

    @Override
    public List<Notification> mapFromMultipleEntitiesToNotifications(
            List<NotificationEntity> entities
    ) {

        List<Notification> notifications = new ArrayList<>();

        if (entities == null) {
            return notifications;
        }

        for (NotificationEntity entity : entities) {
            notifications.add(
                    mapFromEntityToNotification(entity)
            );
        }

        return notifications;
    }

    @Override
    public NotificationEntity mapFromNotificationToEntity(
            Notification notification,
            RoomEntity roomEntity
    ) {

        return new NotificationEntity(
                notification.getId(),
                roomEntity,
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getCreatedAt()
        );
    }
}

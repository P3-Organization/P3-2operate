package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.INotificationDTOMapper;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class NotificationDTOMapper
        implements INotificationDTOMapper {

    @Override
    public NotificationDTO mapToDTO(
            UserNotification userNotification
    ) {

        Notification notification =
                userNotification.getNotification();

        return new NotificationDTO(
                notification.getId(),
                notification.getRoomId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getCreatedAt(),
                userNotification.isRead(),
                userNotification.getReadAt()
        );
    }

    @Override
    public List<NotificationDTO> mapToDTOs(
            List<UserNotification> userNotifications
    ) {

        List<NotificationDTO> notificationDTOs =
                new ArrayList<>();

        for (UserNotification userNotification : userNotifications) {

            notificationDTOs.add(
                    mapToDTO(userNotification)
            );
        }

        return notificationDTOs;
    }
}

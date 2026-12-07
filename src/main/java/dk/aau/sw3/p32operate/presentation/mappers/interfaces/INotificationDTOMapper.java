package dk.aau.sw3.p32operate.presentation.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;

import java.util.List;

public interface INotificationDTOMapper {

    NotificationDTO mapToDTO(
            UserNotification userNotification
    );

    List<NotificationDTO> mapToDTOs(
            List<UserNotification> userNotifications
    );
}

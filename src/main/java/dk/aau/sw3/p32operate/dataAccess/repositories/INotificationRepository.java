package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface INotificationRepository
        extends Repository<NotificationEntity, Integer> {

    Optional<NotificationEntity> findById(Integer id);

    NotificationEntity save(NotificationEntity notification);
}

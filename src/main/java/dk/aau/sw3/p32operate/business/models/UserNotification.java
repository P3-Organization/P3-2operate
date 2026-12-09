package dk.aau.sw3.p32operate.business.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter



public class UserNotification {

    private Long userId;

    private Notification notification;

    private boolean read;

    private LocalDateTime readAt;


}

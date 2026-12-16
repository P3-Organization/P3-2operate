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
public class Notification {

    private Integer id;

    private Integer roomId;

    private String title;

    private String message;

    private NotificationType type;

    private LocalDateTime createdAt;
}

package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.models.BatteryRecommendationModel;
import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.services.interfaces.ICalculateBatteryRecommendation;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificationTriggerService {

    private final IRoomService roomService;
    private final INotificationService notificationService;
    private final ElectricityService electricityService;
    private final ICalculateBatteryRecommendation batteryRecommendationService;

    // Room thresholds
    private static final double MIN_TEMPERATURE = 18.0;
    private static final double MAX_TEMPERATURE = 25.0;
    private static final double MIN_HUMIDITY = 30.0;
    private static final double MAX_HUMIDITY = 60.0;

    // Battery recommendation configuration
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Copenhagen");
    private static final LocalTime EARLIEST_ACTION_TIME = LocalTime.of(0, 0);
    private static final LocalTime LATEST_ACTION_TIME = LocalTime.of(23, 59);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Room notification state
    private record ActiveCondition(
            Integer roomId,
            NotificationType type
    ) {
    }

    private final Set<ActiveCondition> activeConditions =
            new HashSet<>();

    public NotificationTriggerService(
            IRoomService roomService,
            INotificationService notificationService,
            ElectricityService electricityService,
            ICalculateBatteryRecommendation batteryRecommendationService
    ) {
        this.roomService = roomService;
        this.notificationService = notificationService;
        this.electricityService = electricityService;
        this.batteryRecommendationService = batteryRecommendationService;
    }

    // Check room conditions every x seconds
    @Scheduled(fixedDelay = 5000)
    public void checkRoomConditions() {

        for (Room room : roomService.findAllRooms()) {

            Room currentRoom = roomService.findCustomOptionsRoom(room.getRoomId(), 1, 0);

            if (currentRoom.getRecords() == null || currentRoom.getRecords().isEmpty()) {
                continue;
            }

            checkTemperature(currentRoom);
            checkHumidity(currentRoom);
        }
    }

    private void checkTemperature(Room room) {

        Double temperature = room.getTemperature();

        if (temperature == null) {
            return;
        }

        checkCondition(
                room,
                NotificationType.TEMPERATURE_TOO_HIGH,
                temperature > MAX_TEMPERATURE,
                "Temperature too high",
                room.getRoomName() + " has a temperature of "
                        + temperature + " °C."
        );

        checkCondition(
                room,
                NotificationType.TEMPERATURE_TOO_LOW,
                temperature < MIN_TEMPERATURE,
                "Temperature too low",
                room.getRoomName() + " has a temperature of "
                        + temperature + " °C."
        );
    }

    private void checkHumidity(Room room) {

        Double humidity = room.getHumidity();

        if (humidity == null) {
            return;
        }

        checkCondition(
                room,
                NotificationType.HUMIDITY_TOO_HIGH,
                humidity > MAX_HUMIDITY,
                "Humidity too high",
                room.getRoomName() + " has a humidity of "
                        + humidity + "%."
        );

        checkCondition(
                room,
                NotificationType.HUMIDITY_TOO_LOW,
                humidity < MIN_HUMIDITY,
                "Humidity too low",
                room.getRoomName() + " has a humidity of "
                        + humidity + "%."
        );
    }

    private void checkCondition(
            Room room,
            NotificationType type,
            boolean conditionMet,
            String title,
            String message
    ) {

        ActiveCondition condition = new ActiveCondition(room.getRoomId(), type);

        // Reset the condition when measurements return to normal.
        if (!conditionMet) {
            activeConditions.remove(condition);
            return;
        }

        // Prevent duplicate notifications
        if (activeConditions.contains(condition)) {
            return;
        }

        Notification notification = new Notification(
                null,
                room.getRoomId(),
                title,
                message,
                type,
                null
        );

        notificationService.sendToAllUsers(notification);

        activeConditions.add(condition);
    }


    @Scheduled(cron = " 0 44 14 * * *", zone = "Europe/Copenhagen")
    public void checkBatteryConditions() {
        calculateDailyBatteryRecommendation(OffsetDateTime.now(TIME_ZONE));
    }


    void calculateDailyBatteryRecommendation(OffsetDateTime now) {

        LocalDate recommendationDate =
                now.toLocalDate().plusDays(1);

        ElectricityPriceModel prices =
                electricityService.getElectricityPricesFromDate(
                        recommendationDate
                );

        if (prices == null) {
            return;
        }

        OffsetDateTime recommendationDayStart =
                recommendationDate
                        .atStartOfDay(TIME_ZONE)
                        .toOffsetDateTime();

        BatteryRecommendationModel recommendation =
                batteryRecommendationService
                        .calculateBatteryRecommendation(
                                prices,
                                recommendationDayStart,
                                EARLIEST_ACTION_TIME,
                                LATEST_ACTION_TIME
                        )
                        .orElse(null);

        if (recommendation == null) {
            return;
        }

        Notification chargeNotification = new Notification(
                null,
                null,
                "Battery charging recommended",
                "Charging the battery on "
                        + recommendationDate.format(DATE_FORMAT)
                        + " between "
                        + recommendation.chargeStart().format(TIME_FORMAT)
                        + " and "
                        + recommendation.chargeEnd().format(TIME_FORMAT)
                        + " is recommended.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null
        );

        Notification dischargeNotification = new Notification(
                null,
                null,
                "Battery discharging recommended",
                "Using the battery on "
                        + recommendationDate.format(DATE_FORMAT)
                        + " between "
                        + recommendation.useStart().format(TIME_FORMAT)
                        + " and "
                        + recommendation.useEnd().format(TIME_FORMAT)
                        + " is recommended.",
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                null
        );

        notificationService.sendToAllUsers(
                List.of(chargeNotification, dischargeNotification)
        );
    }
}

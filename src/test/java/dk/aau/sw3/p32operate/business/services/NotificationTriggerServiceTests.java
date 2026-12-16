package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.models.*;
import dk.aau.sw3.p32operate.business.services.interfaces.ICalculateBatteryRecommendation;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class NotificationTriggerServiceTests {

    private IRoomService roomService;
    private INotificationService notificationService;
    private ElectricityService electricityService;
    private ICalculateBatteryRecommendation batteryRecommendationService;
    private NotificationTriggerService triggerService;
    private Room room;
    private ElectricityPriceModel prices;
    private BatteryRecommendationModel recommendation;

    private static final OffsetDateTime CALCULATION_TIME =
            OffsetDateTime.parse("2026-12-15T14:44:00+01:00");

    private static final LocalDate RECOMMENDATION_DATE =
            LocalDate.of(2026, 12, 16);

    private static final OffsetDateTime RECOMMENDATION_DAY_START =
            OffsetDateTime.parse("2026-12-16T00:00:00+01:00");

    @BeforeEach
    void setUp() {
        roomService = mock(IRoomService.class);
        notificationService = mock(INotificationService.class);
        electricityService = mock(ElectricityService.class);
        batteryRecommendationService = mock(ICalculateBatteryRecommendation.class);

        triggerService = new NotificationTriggerService(
                roomService,
                notificationService,
                electricityService,
                batteryRecommendationService
        );

        room = createRoom(1, "Room 1", 21.0, 45.0);

        when(roomService.findAllRooms()).thenReturn(List.of(room));

        when(roomService.findCustomOptionsRoom(1, 1, 0)).thenReturn(room);

        prices = new ElectricityPriceModel(RECOMMENDATION_DATE);

        recommendation = new BatteryRecommendationModel(
                OffsetDateTime.parse("2026-12-16T09:00:00+01:00"),
                OffsetDateTime.parse("2026-12-16T11:00:00+01:00"),
                OffsetDateTime.parse("2026-12-16T16:00:00+01:00"),
                OffsetDateTime.parse("2026-12-16T18:00:00+01:00"),
                2,
                0.50,
                1.50
        );
    }

    @Test
    void testTemperatureTooHigh() {
        room.setTemperature(27.0);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
        assertThat(notification.getTitle()).isEqualTo("Temperature too high");
        assertThat(notification.getMessage()).isEqualTo("Room 1 has a temperature of 27.0 °C.");
        assertThat(notification.getId()).isNull();
        assertThat(notification.getCreatedAt()).isNull();
    }

    @Test
    void testTemperatureTooLow() {
        room.setTemperature(16.0);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_LOW);
        assertThat(notification.getTitle()).isEqualTo("Temperature too low");
        assertThat(notification.getMessage()).isEqualTo("Room 1 has a temperature of 16.0 °C.");
    }

    @Test
    void testHumidityTooHigh() {
        room.setHumidity(75.0);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.HUMIDITY_TOO_HIGH);
        assertThat(notification.getTitle()).isEqualTo("Humidity too high");
        assertThat(notification.getMessage()).isEqualTo("Room 1 has a humidity of 75.0%.");
    }

    @Test
    void testHumidityTooLow() {
        room.setHumidity(20.0);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.HUMIDITY_TOO_LOW);
        assertThat(notification.getTitle()).isEqualTo("Humidity too low");
        assertThat(notification.getMessage()).isEqualTo("Room 1 has a humidity of 20.0%.");
    }

    @Test
    void testNormalRoomConditionsDoNotTriggerNotifications() {
        room.setTemperature(21.0);
        room.setHumidity(45.0);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testThresholdValuesDoNotTriggerNotifications() {
        room.setTemperature(18.0);
        room.setHumidity(30.0);
        triggerService.checkRoomConditions();

        room.setTemperature(25.0);
        room.setHumidity(60.0);
        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testRoomWithoutRecordsIsIgnored() {
        room.setRecords(List.of());
        room.setTemperature(0.0);
        room.setHumidity(0.0);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testRoomWithNullRecordsIsIgnored() {
        room.setRecords(null);
        room.setTemperature(0.0);
        room.setHumidity(0.0);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testMissingMeasurementsAreIgnored() {
        room.setTemperature(null);
        room.setHumidity(null);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testMissingTemperatureDoesNotPreventHumidityNotification() {
        room.setTemperature(null);
        room.setHumidity(75.0);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.HUMIDITY_TOO_HIGH);
    }

    @Test
    void testMissingHumidityDoesNotPreventTemperatureNotification() {
        room.setTemperature(27.0);
        room.setHumidity(null);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
    }

    @Test
    void testDuplicateRoomNotificationsArePrevented() {
        room.setTemperature(27.0);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        verify(notificationService, times(1)).sendToAllUsers(any(Notification.class));
    }

    @Test
    void testNotificationCanBeSentAgainAfterConditionIsResolved() {
        room.setTemperature(27.0);
        triggerService.checkRoomConditions();

        room.setTemperature(21.0);
        triggerService.checkRoomConditions();

        room.setTemperature(28.0);
        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService, times(2)).sendToAllUsers(captor.capture());

        List<Notification> notifications = captor.getAllValues();

        assertThat(notifications.size()).isEqualTo(2);

        assertThat(notifications.get(0).getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);

        assertThat(notifications.get(1).getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);

        assertThat(notifications.get(0).getMessage()).isEqualTo("Room 1 has a temperature of 27.0 °C.");

        assertThat(notifications.get(1).getMessage()).isEqualTo("Room 1 has a temperature of 28.0 °C.");
    }

    @Test
    void testMultipleConditionsInSameRoomAreHandledIndependently() {
        room.setTemperature(27.0);
        room.setHumidity(75.0);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService, times(2)).sendToAllUsers(captor.capture());

        List<Notification> notifications = captor.getAllValues();

        assertThat(notifications.size()).isEqualTo(2);

        assertThat(notifications.get(0).getRoomId()).isEqualTo(1);
        assertThat(notifications.get(1).getRoomId()).isEqualTo(1);

        assertThat(notifications.get(0).getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);

        assertThat(notifications.get(1).getType()).isEqualTo(NotificationType.HUMIDITY_TOO_HIGH);
    }

    @Test
    void testConditionsInDifferentRoomsAreHandledIndependently() {
        room.setTemperature(27.0);

        Room secondRoom = createRoom(2, "Room 2", 28.0, 45.0);

        when(roomService.findAllRooms()).thenReturn(List.of(room, secondRoom));

        when(roomService.findCustomOptionsRoom(2, 1, 0)).thenReturn(secondRoom);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService, times(2)).sendToAllUsers(captor.capture());

        List<Notification> notifications = captor.getAllValues();

        assertThat(notifications.size()).isEqualTo(2);

        assertThat(notifications.get(0).getRoomId()).isEqualTo(1);
        assertThat(notifications.get(1).getRoomId()).isEqualTo(2);

        assertThat(notifications.get(0).getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);

        assertThat(notifications.get(1).getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
    }

    @Test
    void testRoomWithoutRecordsDoesNotPreventOtherRoomsBeingChecked() {
        room.setRecords(List.of());

        Room secondRoom = createRoom(2, "Room 2", 16.0, 45.0);

        when(roomService.findAllRooms()).thenReturn(List.of(room, secondRoom));

        when(roomService.findCustomOptionsRoom(2, 1, 0)).thenReturn(secondRoom);

        triggerService.checkRoomConditions();

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        verify(notificationService).sendToAllUsers(captor.capture());

        Notification notification = captor.getValue();

        assertThat(notification.getRoomId()).isEqualTo(2);

        assertThat(notification.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_LOW);
    }

    @Test
    void testFailedRoomNotificationIsRetried() {
        room.setTemperature(27.0);

        doThrow(new RuntimeException("Notification sending failed"))
                .doNothing()
                .when(notificationService)
                .sendToAllUsers(any(Notification.class));

        assertThatThrownBy(() -> triggerService.checkRoomConditions()).isInstanceOf(RuntimeException.class);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        verify(notificationService, times(2)).sendToAllUsers(any(Notification.class));
    }

    @Test
    void testElectricityPricesAreRetrievedForNextDay() {
        mockBatteryRecommendation();

        triggerService.calculateDailyBatteryRecommendation(CALCULATION_TIME);

        verify(electricityService).getElectricityPricesFromDate(RECOMMENDATION_DATE);
    }

    @Test
    void testBatteryRecommendationReceivesCorrectArguments() {
        mockBatteryRecommendation();

        triggerService.calculateDailyBatteryRecommendation(CALCULATION_TIME);

        verify(batteryRecommendationService)
                .calculateBatteryRecommendation(
                        prices,
                        RECOMMENDATION_DAY_START,
                        LocalTime.of(0, 0),
                        LocalTime.of(23, 59)
                );
    }

    @Test
    void testBatteryNotificationsAreSentImmediatelyAfterCalculation() {
        mockBatteryRecommendation();

        triggerService.calculateDailyBatteryRecommendation(CALCULATION_TIME);

        verify(notificationService).sendToAllUsers(
                argThat((List<Notification> notifications) -> {

                    assertThat(notifications.size()).isEqualTo(2);

                    Notification charge = notifications.get(0);
                    Notification discharge = notifications.get(1);

                    assertThat(charge.getRoomId()).isNull();
                    assertThat(charge.getId()).isNull();
                    assertThat(charge.getCreatedAt()).isNull();

                    assertThat(charge.getType()).isEqualTo(NotificationType.BATTERY_CHARGE_RECOMMENDED);

                    assertThat(charge.getTitle()).isEqualTo("Battery charging recommended");

                    assertThat(charge.getMessage())
                            .isEqualTo(
                                    "Charging the battery on 16/12/2026 "
                                            + "between 09:00 and 11:00 is recommended."
                            );

                    assertThat(discharge.getRoomId()).isNull();
                    assertThat(discharge.getId()).isNull();
                    assertThat(discharge.getCreatedAt()).isNull();

                    assertThat(discharge.getType())
                            .isEqualTo(
                                    NotificationType.BATTERY_DISCHARGE_RECOMMENDED
                            );

                    assertThat(discharge.getTitle()).isEqualTo("Battery discharging recommended");

                    assertThat(discharge.getMessage())
                            .isEqualTo(
                                    "Using the battery on 16/12/2026 "
                                            + "between 16:00 and 18:00 is recommended."
                            );

                    return true;
                })
        );
    }

    @Test
    void testUnavailableElectricityPricesDoNotTriggerNotifications() {
        when(electricityService.getElectricityPricesFromDate(RECOMMENDATION_DATE)).thenReturn(null);

        triggerService.calculateDailyBatteryRecommendation(CALCULATION_TIME);

        verifyNoInteractions(batteryRecommendationService);
        verifyNoInteractions(notificationService);
    }

    @Test
    void testNoSuitableRecommendationDoesNotTriggerNotifications() {
        when(electricityService.getElectricityPricesFromDate(RECOMMENDATION_DATE)).thenReturn(prices);

        when(batteryRecommendationService.calculateBatteryRecommendation(
                prices,
                RECOMMENDATION_DAY_START,
                LocalTime.of(0, 0),
                LocalTime.of(23, 59)
        )).thenReturn(Optional.empty());

        triggerService.calculateDailyBatteryRecommendation(CALCULATION_TIME);

        verify(batteryRecommendationService)
                .calculateBatteryRecommendation(
                        prices,
                        RECOMMENDATION_DAY_START,
                        LocalTime.of(0, 0),
                        LocalTime.of(23, 59)
                );

        verifyNoInteractions(notificationService);
    }

    @Test
    void testBatteryNotificationSendingFailureIsPropagated() {
        mockBatteryRecommendation();

        doThrow(new RuntimeException("Notification sending failed"))
                .when(notificationService)
                .sendToAllUsers(anyList());

        assertThatThrownBy(() ->
                triggerService.calculateDailyBatteryRecommendation(
                        CALCULATION_TIME
                )
        ).isInstanceOf(RuntimeException.class)
                .hasMessage("Notification sending failed");

        verify(notificationService, times(1))
                .sendToAllUsers(anyList());
    }

    private Room createRoom(
            Integer roomId,
            String roomName,
            Double temperature,
            Double humidity
    ) {
        Room room = new Room();

        room.setRoomId(roomId);
        room.setRoomName(roomName);
        room.setTemperature(temperature);
        room.setHumidity(humidity);
        room.setRecords(List.of(mock(RoomRecord.class)));

        return room;
    }

    private void mockBatteryRecommendation() {
        when(electricityService.getElectricityPricesFromDate(RECOMMENDATION_DATE)).thenReturn(prices);

        when(batteryRecommendationService.calculateBatteryRecommendation(
                prices,
                RECOMMENDATION_DAY_START,
                LocalTime.of(0, 0),
                LocalTime.of(23, 59)
        )).thenReturn(Optional.of(recommendation));
    }
}


package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.models.BatteryRecommendationModel;
import dk.aau.sw3.p32operate.business.models.ElectricityPriceModel;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.Room;
import dk.aau.sw3.p32operate.business.models.RoomRecord;
import dk.aau.sw3.p32operate.business.services.interfaces.ICalculateBatteryRecommendation;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.business.services.interfaces.IRoomService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class NotificationTriggerServiceTests {

    private IRoomService roomService;
    private INotificationService notificationService;
    private ElectricityService electricityService;
    private ICalculateBatteryRecommendation batteryRecommendationService;

    private NotificationTriggerService triggerService;

    private Room room;

    private ElectricityPriceModel prices;
    private BatteryRecommendationModel recommendation;

    private final LocalDate testDate =
            LocalDate.of(2026, 12, 14);

    @BeforeEach
    void setUp() {

        roomService = mock(IRoomService.class);
        notificationService = mock(INotificationService.class);
        electricityService = mock(ElectricityService.class);
        batteryRecommendationService =
                mock(ICalculateBatteryRecommendation.class);

        triggerService = new NotificationTriggerService(
                roomService,
                notificationService,
                electricityService,
                batteryRecommendationService
        );

        room = new Room();
        room.setRoomId(1);
        room.setRoomName("Room 1");
        room.setTemperature(21.0);
        room.setHumidity(45.0);
        room.setRecords(List.of(mock(RoomRecord.class)));

        when(roomService.findAllRooms())
                .thenReturn(List.of(room));

        when(roomService.findCustomOptionsRoom(1, 1, 0))
                .thenReturn(room);

        prices = new ElectricityPriceModel(testDate);

        recommendation = new BatteryRecommendationModel(
                time(9, 0),
                time(11, 0),
                time(16, 0),
                time(18, 0),
                2,
                0.50,
                1.50
        );
    }


    // Room notification tests


    @Test
    void testTemperatureTooHigh() {

        room.setTemperature(27.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                1,
                1
        );
    }

    @Test
    void testTemperatureTooLow() {

        room.setTemperature(16.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_LOW,
                1,
                1
        );
    }

    @Test
    void testHumidityTooHigh() {

        room.setHumidity(75.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.HUMIDITY_TOO_HIGH,
                1,
                1
        );
    }

    @Test
    void testHumidityTooLow() {

        room.setHumidity(20.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.HUMIDITY_TOO_LOW,
                1,
                1
        );
    }

    @Test
    void testNormalRoomConditions() {

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testMeasurementsAtThresholds() {

        room.setTemperature(18.0);
        room.setHumidity(30.0);

        triggerService.checkRoomConditions();

        room.setTemperature(25.0);
        room.setHumidity(60.0);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testRoomWithoutMeasurements() {

        room.setRecords(List.of());
        room.setTemperature(0.0);
        room.setHumidity(0.0);

        triggerService.checkRoomConditions();

        verifyNoInteractions(notificationService);
    }

    @Test
    void testMissingMeasurements() {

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

        verifyNotification(
                NotificationType.HUMIDITY_TOO_HIGH,
                1,
                1
        );
    }

    @Test
    void testMissingHumidityDoesNotPreventTemperatureNotification() {

        room.setHumidity(null);
        room.setTemperature(27.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                1,
                1
        );
    }

    @Test
    void testDuplicateRoomNotificationsArePrevented() {

        room.setTemperature(27.0);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        verify(notificationService, times(1))
                .sendToAllUsers(any(Notification.class));
    }

    @Test
    void testNotificationCanBeTriggeredAgainAfterRecovery() {

        room.setTemperature(27.0);
        triggerService.checkRoomConditions();

        room.setTemperature(21.0);
        triggerService.checkRoomConditions();

        room.setTemperature(27.0);
        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                1,
                2
        );
    }

    @Test
    void testMultipleConditionsInSameRoom() {

        room.setTemperature(27.0);
        room.setHumidity(75.0);

        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                1,
                1
        );

        verifyNotification(
                NotificationType.HUMIDITY_TOO_HIGH,
                1,
                1
        );

        verify(notificationService, times(2))
                .sendToAllUsers(any(Notification.class));
    }

    @Test
    void testMultipleRoomsAreTrackedIndependently() {

        room.setTemperature(27.0);

        Room secondRoom = new Room();
        secondRoom.setRoomId(2);
        secondRoom.setRoomName("Room 2");
        secondRoom.setTemperature(28.0);
        secondRoom.setHumidity(45.0);
        secondRoom.setRecords(
                List.of(mock(RoomRecord.class))
        );

        when(roomService.findAllRooms())
                .thenReturn(List.of(room, secondRoom));

        when(roomService.findCustomOptionsRoom(2, 1, 0))
                .thenReturn(secondRoom);

        triggerService.checkRoomConditions();
        triggerService.checkRoomConditions();

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                1,
                1
        );

        verifyNotification(
                NotificationType.TEMPERATURE_TOO_HIGH,
                2,
                1
        );

        verify(notificationService, times(2))
                .sendToAllUsers(any(Notification.class));
    }


    // Battery notification tests

    @Test
    void testRecommendationIsCalculatedOncePerDay() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(8, 1));
        triggerService.checkBatteryConditions(time(8, 2));

        verify(electricityService, times(1))
                .getElectricityPricesFromDate(testDate);

        verify(batteryRecommendationService, times(1))
                .calculateBatteryRecommendation(
                        eq(prices),
                        eq(time(8, 0)),
                        eq(LocalTime.of(8, 0)),
                        eq(LocalTime.of(18, 0))
                );

        verifyNoInteractions(notificationService);
    }

    @Test
    void testNoRecommendationIsNotRecalculated() {

        when(electricityService
                .getElectricityPricesFromDate(testDate))
                .thenReturn(prices);

        when(batteryRecommendationService
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                ))
                .thenReturn(Optional.empty());

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(8, 1));
        triggerService.checkBatteryConditions(time(8, 2));

        verify(electricityService, times(1))
                .getElectricityPricesFromDate(testDate);

        verify(batteryRecommendationService, times(1))
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                );

        verifyNoInteractions(notificationService);
    }

    @Test
    void testUnavailableElectricityPricesAreRetried() {

        when(electricityService
                .getElectricityPricesFromDate(testDate))
                .thenReturn(null, prices);

        when(batteryRecommendationService
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                ))
                .thenReturn(Optional.of(recommendation));

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(8, 1));

        verify(electricityService, times(2))
                .getElectricityPricesFromDate(testDate);

        verify(batteryRecommendationService, times(1))
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                );
    }

    @Test
    void testChargingNotificationIsTriggered() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(9, 0));

        verifyNotification(
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null,
                1
        );

        verify(notificationService, times(1))
                .sendToAllUsers(any(Notification.class));
    }

    @Test
    void testDischargingNotificationIsTriggered() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(16, 0));

        verifyNotification(
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                null,
                1
        );

        verify(notificationService, times(1))
                .sendToAllUsers(any(Notification.class));
    }

    @Test
    void testDuplicateBatteryNotificationsArePrevented() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));

        triggerService.checkBatteryConditions(time(9, 0));
        triggerService.checkBatteryConditions(time(9, 1));
        triggerService.checkBatteryConditions(time(9, 2));

        triggerService.checkBatteryConditions(time(16, 0));
        triggerService.checkBatteryConditions(time(16, 1));
        triggerService.checkBatteryConditions(time(16, 2));

        verifyNotification(
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null,
                1
        );

        verifyNotification(
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                null,
                1
        );

        verify(notificationService, times(2))
                .sendToAllUsers(any(Notification.class));
    }

    @Test
    void testNoNotificationsOutsideRecommendedPeriods() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(11, 0));
        triggerService.checkBatteryConditions(time(14, 0));
        triggerService.checkBatteryConditions(time(18, 0));
        triggerService.checkBatteryConditions(time(20, 0));

        verifyNoInteractions(notificationService);
    }

    @Test
    void testRecommendationIsRecalculatedOnNewDay() {

        mockBatteryRecommendation();

        triggerService.checkBatteryConditions(time(8, 0));

        triggerService.checkBatteryConditions(
                time(8, 0).plusDays(1)
        );

        verify(electricityService, times(1))
                .getElectricityPricesFromDate(testDate);

        verify(electricityService, times(1))
                .getElectricityPricesFromDate(
                        testDate.plusDays(1)
                );
    }

    @Test
    void testBatteryNotificationStateResetsOnNewDay() {

        ElectricityPriceModel nextDayPrices =
                new ElectricityPriceModel(testDate.plusDays(1));

        BatteryRecommendationModel nextDayRecommendation =
                new BatteryRecommendationModel(
                        time(9, 0).plusDays(1),
                        time(11, 0).plusDays(1),
                        time(16, 0).plusDays(1),
                        time(18, 0).plusDays(1),
                        2,
                        0.50,
                        1.50
                );

        when(electricityService
                .getElectricityPricesFromDate(testDate))
                .thenReturn(prices);

        when(electricityService
                .getElectricityPricesFromDate(
                        testDate.plusDays(1)
                ))
                .thenReturn(nextDayPrices);

        when(batteryRecommendationService
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                ))
                .thenReturn(
                        Optional.of(recommendation),
                        Optional.of(nextDayRecommendation)
                );

        triggerService.checkBatteryConditions(time(8, 0));
        triggerService.checkBatteryConditions(time(9, 0));
        triggerService.checkBatteryConditions(time(16, 0));

        triggerService.checkBatteryConditions(
                time(8, 0).plusDays(1)
        );

        triggerService.checkBatteryConditions(
                time(9, 0).plusDays(1)
        );

        triggerService.checkBatteryConditions(
                time(16, 0).plusDays(1)
        );

        verifyNotification(
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null,
                2
        );

        verifyNotification(
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                null,
                2
        );
    }


    // Helper methods


    private OffsetDateTime time(int hour, int minute) {

        return OffsetDateTime.parse(
                testDate + "T00:00:00+01:00"
        ).withHour(hour).withMinute(minute);
    }

    private void mockBatteryRecommendation() {

        when(electricityService
                .getElectricityPricesFromDate(testDate))
                .thenReturn(prices);

        when(batteryRecommendationService
                .calculateBatteryRecommendation(
                        any(), any(), any(), any()
                ))
                .thenReturn(Optional.of(recommendation));
    }

    private void verifyNotification(
            NotificationType type,
            Integer roomId,
            int expectedCount
    ) {

        verify(notificationService, times(expectedCount))
                .sendToAllUsers(argThat(notification ->
                        notification != null
                                && notification.getType() == type
                                && java.util.Objects.equals(
                                notification.getRoomId(),
                                roomId
                        )
                ));
    }
}

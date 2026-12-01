package taxi.patterns.observer;

import taxi.domain.models.Ride;
import taxi.domain.models.RideStatus;
import taxi.notification.NotificationService;

public class PassengerNotificationObserver implements RideObserver {
    private final NotificationService notifications;

    public PassengerNotificationObserver(NotificationService notifications) {
        this.notifications = notifications;
    }

    @Override
    public void onRideStatusChanged(Ride ride, RideStatus oldStatus, RideStatus newStatus) {
        notifications.notify(ride.getPassenger().getName(),
                "Ride #" + ride.getId() + " changed from " + oldStatus + " to " + newStatus);
    }
}
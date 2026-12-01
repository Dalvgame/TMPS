package taxi.patterns.observer;

import taxi.domain.models.Ride;
import taxi.domain.models.RideStatus;

public class DriverAvailabilityObserver implements RideObserver {
    @Override
    public void onRideStatusChanged(Ride ride, RideStatus oldStatus, RideStatus newStatus) {
        boolean free = newStatus == RideStatus.COMPLETED || newStatus == RideStatus.CANCELLED;
        ride.getDriver().setAvailable(free);
    }
}
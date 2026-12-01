package taxi.patterns.observer;

import taxi.domain.models.Ride;
import taxi.domain.models.RideStatus;

public interface RideObserver {
    void onRideStatusChanged(Ride ride, RideStatus oldStatus, RideStatus newStatus);
}
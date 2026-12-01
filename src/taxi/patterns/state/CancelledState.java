package taxi.patterns.state;

import taxi.domain.models.RideStatus;

public class CancelledState implements RideState {
    @Override
    public RideStatus status() { return RideStatus.CANCELLED; }
}
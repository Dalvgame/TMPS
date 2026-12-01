package taxi.patterns.state;

import taxi.domain.models.RideStatus;

public class CompletedState implements RideState {
    @Override
    public RideStatus status() { return RideStatus.COMPLETED; }
}
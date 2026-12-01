package taxi.patterns.state;

import taxi.domain.models.RideStatus;

public class InProgressState implements RideState {
    @Override
    public RideStatus status() { return RideStatus.IN_PROGRESS; }

    @Override
    public RideState complete() { return new CompletedState(); }
}
package taxi.patterns.state;

import taxi.domain.models.RideStatus;

public class AcceptedState implements RideState {
    @Override
    public RideStatus status() { return RideStatus.ACCEPTED; }

    @Override
    public RideState start() { return new InProgressState(); }

    @Override
    public RideState cancel() { return new CancelledState(); }
}
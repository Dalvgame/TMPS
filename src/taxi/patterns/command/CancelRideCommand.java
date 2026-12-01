package taxi.patterns.command;

import taxi.patterns.state.TrackedRide;

public class CancelRideCommand extends RideCommandBase {
    public CancelRideCommand(TrackedRide ride) { super(ride); }

    @Override
    protected void perform() { ride.cancel(); }

    @Override
    public String describe() { return "Cancel ride #" + ride.getRide().getId(); }
}
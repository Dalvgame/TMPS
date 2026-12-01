package taxi.patterns.command;

import taxi.patterns.state.TrackedRide;

public class CompleteRideCommand extends RideCommandBase {
    public CompleteRideCommand(TrackedRide ride) { super(ride); }

    @Override
    protected void perform() { ride.complete(); }

    @Override
    public String describe() { return "Complete ride #" + ride.getRide().getId(); }
}
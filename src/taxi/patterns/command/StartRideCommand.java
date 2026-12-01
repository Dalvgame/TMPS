package taxi.patterns.command;

import taxi.patterns.state.TrackedRide;

public class StartRideCommand extends RideCommandBase {
    public StartRideCommand(TrackedRide ride) { super(ride); }

    @Override
    protected void perform() { ride.start(); }

    @Override
    public String describe() { return "Start ride #" + ride.getRide().getId(); }
}
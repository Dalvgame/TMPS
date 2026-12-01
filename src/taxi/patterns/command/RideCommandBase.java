package taxi.patterns.command;

import taxi.patterns.state.RideState;
import taxi.patterns.state.TrackedRide;

public abstract class RideCommandBase implements RideCommand {
    protected final TrackedRide ride;      // the Receiver
    private RideState previous;

    protected RideCommandBase(TrackedRide ride) {
        this.ride = ride;
    }

    @Override
    public void execute() {
        RideState before = ride.getState();
        perform();                // throws IllegalStateException if the transition is forbidden
        previous = before;        // remembered only if perform() succeeded
    }

    @Override
    public void undo() {
        if (previous != null) {
            ride.restore(previous);
            previous = null;
        }
    }

    protected abstract void perform();
}
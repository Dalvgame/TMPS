package taxi.patterns.state;

import taxi.domain.models.Ride;
import taxi.domain.models.RideStatus;
import taxi.patterns.observer.RideObserver;

import java.util.ArrayList;
import java.util.List;

public class TrackedRide {
    private final Ride ride;
    private RideState state = new AcceptedState();
    private final List<RideObserver> observers = new ArrayList<>();

    public TrackedRide(Ride ride) {
        this.ride = ride;
    }

    public Ride getRide() { return ride; }
    public RideState getState() { return state; }
    public RideStatus getStatus() { return state.status(); }

    // ---- Observer: subject side ----
    public void subscribe(RideObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(RideObserver observer) {
        observers.remove(observer);
    }

    // ---- State: the context delegates to its current state ----
    public void start() { moveTo(state.start()); }
    public void complete() { moveTo(state.complete()); }
    public void cancel() { moveTo(state.cancel()); }

    /** Used by commands to undo a transition. */
    public void restore(RideState previous) { moveTo(previous); }

    private void moveTo(RideState next) {
        RideStatus oldStatus = state.status();
        state = next;
        ride.setStatus(next.status());   // keep the Ride model in sync
        for (RideObserver observer : new ArrayList<>(observers)) {   // copy: safe if someone unsubscribes
            observer.onRideStatusChanged(ride, oldStatus, next.status());
        }
    }
}
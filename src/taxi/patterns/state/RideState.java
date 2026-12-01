package taxi.patterns.state;

import taxi.domain.models.RideStatus;

public interface RideState {
    RideStatus status();

    default RideState start() { throw forbidden("start"); }
    default RideState complete() { throw forbidden("complete"); }
    default RideState cancel() { throw forbidden("cancel"); }

    default IllegalStateException forbidden(String action) {
        return new IllegalStateException("Cannot " + action + " a ride that is " + status());
    }
}
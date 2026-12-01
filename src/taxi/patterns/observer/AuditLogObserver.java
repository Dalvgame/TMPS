package taxi.patterns.observer;

import taxi.domain.models.Ride;
import taxi.domain.models.RideStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLogObserver implements RideObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onRideStatusChanged(Ride ride, RideStatus oldStatus, RideStatus newStatus) {
        entries.add("Ride #" + ride.getId() + ": " + oldStatus + " -> " + newStatus);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }
}
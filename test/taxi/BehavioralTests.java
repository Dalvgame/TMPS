package taxi;

import taxi.domain.factory.EconomyDriverFactory;
import taxi.domain.models.*;
import taxi.notification.NotificationService;
import taxi.patterns.command.*;
import taxi.patterns.observer.*;
import taxi.patterns.state.TrackedRide;

import java.util.ArrayList;
import java.util.List;

public class BehavioralTests {

    private static int passed = 0;
    private static int failed = 0;

    private static final Location A = new Location("A", 0, 0);
    private static final Location B = new Location("B", 3, 4);

    public static void main(String[] args) {
        // State
        run("state_follows_the_ride_lifecycle", BehavioralTests::stateLifecycle);
        run("state_rejects_forbidden_transitions", BehavioralTests::stateRejects);
        run("state_cancel_from_accepted_is_terminal", BehavioralTests::stateCancel);
        // Observer
        run("observer_notifies_all_subscribers", BehavioralTests::observerAll);
        run("observer_skips_unsubscribed", BehavioralTests::observerUnsubscribed);
        run("observer_receives_old_and_new_status", BehavioralTests::observerStatuses);
        // Command
        run("command_execute_then_undo_restores_state", BehavioralTests::commandUndo);
        run("command_rejected_is_not_in_history", BehavioralTests::commandRejected);
        run("command_undo_is_last_in_first_out", BehavioralTests::commandLifo);
        // Interaction
        run("interaction_command_state_observer", BehavioralTests::interaction);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- State ----------
    static void stateLifecycle() {
        TrackedRide t = newTracked();
        assertEquals(RideStatus.ACCEPTED, t.getStatus());
        t.start();
        assertEquals(RideStatus.IN_PROGRESS, t.getStatus());
        t.complete();
        assertEquals(RideStatus.COMPLETED, t.getStatus());
        assertEquals(RideStatus.COMPLETED, t.getRide().getStatus());   // Ride model stays in sync
    }

    static void stateRejects() {
        TrackedRide t = newTracked();
        assertThrows(IllegalStateException.class, t::complete);        // accepted -> complete is forbidden
        t.start();
        assertThrows(IllegalStateException.class, t::cancel);          // in progress -> cancel is forbidden
        assertThrows(IllegalStateException.class, t::start);           // in progress -> start is forbidden
        t.complete();
        assertThrows(IllegalStateException.class, t::cancel);          // completed is terminal
        assertEquals(RideStatus.COMPLETED, t.getStatus());             // failed attempts changed nothing
    }

    static void stateCancel() {
        TrackedRide t = newTracked();
        t.cancel();
        assertEquals(RideStatus.CANCELLED, t.getStatus());
        assertThrows(IllegalStateException.class, t::start);
    }

    // ---------- Observer ----------
    static void observerAll() {
        TrackedRide t = newTracked();
        RecordingObserver a = new RecordingObserver();
        RecordingObserver b = new RecordingObserver();
        t.subscribe(a);
        t.subscribe(b);
        t.start();
        assertEquals(1, a.calls);
        assertEquals(1, b.calls);
    }

    static void observerUnsubscribed() {
        TrackedRide t = newTracked();
        RecordingObserver a = new RecordingObserver();
        RecordingObserver b = new RecordingObserver();
        t.subscribe(a);
        t.subscribe(b);
        t.unsubscribe(b);
        t.start();
        assertEquals(1, a.calls);
        assertEquals(0, b.calls);
    }

    static void observerStatuses() {
        TrackedRide t = newTracked();
        RecordingObserver a = new RecordingObserver();
        t.subscribe(a);
        t.start();
        assertEquals(RideStatus.ACCEPTED, a.oldStatus);
        assertEquals(RideStatus.IN_PROGRESS, a.newStatus);
    }

    // ---------- Command ----------
    static void commandUndo() {
        TrackedRide t = newTracked();
        RideCommandInvoker invoker = new RideCommandInvoker();
        invoker.execute(new StartRideCommand(t));
        assertEquals(RideStatus.IN_PROGRESS, t.getStatus());
        invoker.undoLast();
        assertEquals(RideStatus.ACCEPTED, t.getStatus());
    }

    static void commandRejected() {
        TrackedRide t = newTracked();
        RideCommandInvoker invoker = new RideCommandInvoker();
        boolean ok = invoker.execute(new CompleteRideCommand(t));      // forbidden from ACCEPTED
        assertTrue(!ok, "forbidden command must report failure");
        assertEquals(0, invoker.getHistory().size());
        assertEquals(RideStatus.ACCEPTED, t.getStatus());
    }

    static void commandLifo() {
        TrackedRide t = newTracked();
        RideCommandInvoker invoker = new RideCommandInvoker();
        invoker.execute(new StartRideCommand(t));
        invoker.execute(new CompleteRideCommand(t));
        invoker.undoLast();
        assertEquals(RideStatus.IN_PROGRESS, t.getStatus());
        invoker.undoLast();
        assertEquals(RideStatus.ACCEPTED, t.getStatus());
        assertTrue(!invoker.undoLast(), "nothing left to undo");
    }

    // ---------- Interaction: Command -> State -> Observers ----------
    static void interaction() {
        TrackedRide t = newTracked();                                  // driver starts unavailable
        AuditLogObserver audit = new AuditLogObserver();
        List<String> sent = new ArrayList<>();
        NotificationService collector = (recipient, message) -> sent.add(recipient + ": " + message);
        t.subscribe(new DriverAvailabilityObserver());
        t.subscribe(audit);
        t.subscribe(new PassengerNotificationObserver(collector));
        RideCommandInvoker invoker = new RideCommandInvoker();

        invoker.execute(new StartRideCommand(t));
        invoker.execute(new CompleteRideCommand(t));
        assertTrue(t.getRide().getDriver().isAvailable(), "driver must be free after completion");
        assertEquals(2, audit.getEntries().size());
        assertEquals(2, sent.size());

        invoker.undoLast();                                            // undo also notifies observers
        assertTrue(!t.getRide().getDriver().isAvailable(), "driver must be busy again after undo");
        assertEquals(3, audit.getEntries().size());
        assertEquals("Ride #1: COMPLETED -> IN_PROGRESS", audit.getEntries().get(2));
    }

    // ---------- helpers ----------
    static TrackedRide newTracked() {
        Driver driver = new EconomyDriverFactory().createDriver(7, "Test", "Car", A);
        driver.setAvailable(false);                                    // as RideService leaves it
        Ride ride = Ride.builder().id(1).passenger(new Passenger(1, "Alex"))
                .driver(driver).pickup(A).destination(B).fare(10).build();
        return new TrackedRide(ride);
    }

    static class RecordingObserver implements RideObserver {
        int calls;
        RideStatus oldStatus;
        RideStatus newStatus;

        @Override
        public void onRideStatusChanged(Ride ride, RideStatus oldStatus, RideStatus newStatus) {
            calls++;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
        }
    }

    interface Check { void run() throws Exception; }

    static void run(String name, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  " + name + " -> " + e.getMessage());
        }
    }

    static void assertEquals(double expected, double actual) {
        if (Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void assertThrows(Class<? extends Throwable> type, Check check) {
        try {
            check.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) {
                return;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
package taxi.client;

import taxi.domain.factory.EconomyDriverFactory;
import taxi.domain.factory.PremiumDriverFactory;
import taxi.domain.models.Location;
import taxi.domain.models.Passenger;
import taxi.domain.models.Ride;
import taxi.legacy.LegacySmsGateway;
import taxi.matching.NearestDriverMatcher;
import taxi.notification.ConsoleNotificationService;
import taxi.notification.NotificationService;
import taxi.patterns.adapter.SmsNotificationAdapter;
import taxi.patterns.command.CancelRideCommand;
import taxi.patterns.command.CompleteRideCommand;
import taxi.patterns.command.RideCommandInvoker;
import taxi.patterns.command.StartRideCommand;
import taxi.patterns.decorator.BookingFeeDecorator;
import taxi.patterns.decorator.SurgePricingDecorator;
import taxi.patterns.observer.AuditLogObserver;
import taxi.patterns.observer.DriverAvailabilityObserver;
import taxi.patterns.observer.PassengerNotificationObserver;
import taxi.patterns.observer.RideObserver;
import taxi.patterns.proxy.AuthorizedRideBookingProxy;
import taxi.patterns.state.TrackedRide;
import taxi.pricing.FareCalculator;
import taxi.pricing.StandardFareCalculator;
import taxi.repository.DriverRepository;
import taxi.repository.InMemoryDriverRepository;
import taxi.service.RideBooking;
import taxi.service.RideService;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Lab4Main {
    public static void main(String[] args) {
        Location center = new Location("Centru", 0, 0);
        Location airport = new Location("Aeroport", 10, 4);

        // ---- Lab 2 (creational): Singleton repository + Factory Method drivers ----
        DriverRepository repo = InMemoryDriverRepository.getInstance();
        repo.save(new EconomyDriverFactory().createDriver(1, "Ion", "Dacia Logan", new Location("Ciocana", 2, 3)));
        repo.save(new PremiumDriverFactory().createDriver(2, "Maria", "Mercedes E-Class", new Location("Rascani", -1, 1)));

        // ---- Lab 3 (structural): Decorator, Adapter, Proxy ----
        FareCalculator fare = new BookingFeeDecorator(
                new SurgePricingDecorator(new StandardFareCalculator(), 1.5), 10.0);

        Map<String, String> phoneBook = new HashMap<>();
        phoneBook.put("Alex", "+37360000001");
        NotificationService sms = new SmsNotificationAdapter(new LegacySmsGateway(), phoneBook);

        RideBooking booking = new AuthorizedRideBookingProxy(
                new RideService(repo, new NearestDriverMatcher(), fare, new ConsoleNotificationService()),
                Set.of(99));

        System.out.println("=== 1. Create a ride (Proxy -> RideService -> Decorator, Builder) ===");
        Passenger alex = new Passenger(1, "Alex");
        Ride ride = booking.requestRide(alex, center, airport).orElseThrow();
        System.out.println(ride);

        // ---- Lab 4 (behavioral): State + Observer + Command ----
        TrackedRide tracked = new TrackedRide(ride);            // State context and Observer subject

        AuditLogObserver audit = new AuditLogObserver();
        RideObserver passengerSms = new PassengerNotificationObserver(sms);
        tracked.subscribe(passengerSms);                         // Observer: subscribe at runtime
        tracked.subscribe(new DriverAvailabilityObserver());
        tracked.subscribe(audit);

        RideCommandInvoker invoker = new RideCommandInvoker();

        System.out.println("\n=== 2. Start the ride (Command -> State -> Observers -> SMS adapter) ===");
        invoker.execute(new StartRideCommand(tracked));

        System.out.println("\n=== 3. Forbidden transition: cancel while in progress ===");
        invoker.execute(new CancelRideCommand(tracked));

        System.out.println("\n=== 4. Undo the start (Command undo restores the previous State) ===");
        invoker.undoLast();
        System.out.println("Status now: " + tracked.getStatus());

        System.out.println("\n=== 5. Start again, then stop the passenger's SMS at runtime ===");
        invoker.execute(new StartRideCommand(tracked));
        tracked.unsubscribe(passengerSms);                       // Observer: unsubscribe at runtime
        invoker.execute(new CompleteRideCommand(tracked));       // no SMS this time
        System.out.println("Driver available again? " + ride.getDriver().isAvailable());

        System.out.println("\n=== 6. Audit log (Observer) and command history (Command) ===");
        audit.getEntries().forEach(System.out::println);
        System.out.println("History, newest first: " + invoker.getHistory());
    }
}
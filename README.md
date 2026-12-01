# Online Taxi App

A console taxi application in Java, built step by step for the TMPS course (Tehnici și Mecanisme de Proiectare Software). A passenger requests a ride, the system finds the nearest driver, calculates the fare, and then follows the ride through its whole life: start, complete or cancel, with undo and automatic notifications.

## Labs overview

| Lab | Topic | Patterns and principles |
|---|---|---|
| 1 | SOLID principles | Single Responsibility, Open/Closed, Dependency Inversion |
| 2 | Creational patterns | Singleton, Builder, Factory Method |
| 3 | Structural patterns | Decorator, Adapter, Proxy |
| 4 | Behavioral patterns | State, Observer, Command |

## Lab 4: Behavioral patterns

| Pattern | Classes | Purpose |
|---|---|---|
| State | `TrackedRide`, `RideState`, `AcceptedState`, `InProgressState`, `CompletedState`, `CancelledState` | A ride has a strict lifecycle. Each state decides which transitions are legal, with no `switch` on a status. |
| Observer | `RideObserver`, `PassengerNotificationObserver`, `DriverAvailabilityObserver`, `AuditLogObserver` | Every status change is announced to subscribers, who can join or leave at runtime. |
| Command | `RideCommand`, `RideCommandBase`, `StartRideCommand`, `CompleteRideCommand`, `CancelRideCommand`, `RideCommandInvoker` | Ride actions are objects: they can be rejected, recorded in a history and undone. |

### How the patterns work together

```
Main -> RideCommandInvoker -> RideCommand -> TrackedRide (State) -> RideObservers
                                                                      |
                                                  SmsNotificationAdapter -> LegacySmsGateway
```

A command changes the ride's state, the state change is announced to the observers, and the passenger observer sends its message through the SMS adapter from Lab 3. The ride itself is created through the Proxy, the Decorator fare chain and the Builder from the earlier labs.

## Requirements

JDK 11 or newer. No external libraries.

## Build

```bash
javac -d out $(find src test -name "*.java")
```

PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src,test).FullName
```

## Run the demos

```bash
java -cp out taxi.client.Main        # Lab 3 demo (structural patterns)
java -cp out taxi.client.Lab4Main    # Lab 4 demo (behavioral patterns)
```

## Run the tests

```bash
java -cp out taxi.PatternTests       # Lab 3 tests
java -cp out taxi.BehavioralTests    # Lab 4 tests
```

Each runner prints one `PASS` or `FAIL` line per test and a final count.

## Project structure

```
TMPS/
├── README.md
├── REPORT.md
├── src/taxi/
│   ├── client/         Main (Lab 3 demo), Lab4Main (Lab 4 demo)
│   ├── domain/
│   │   ├── models/     Location, Passenger, Driver, Ride, RideStatus, PaymentMethod,
│   │   │               Vehicle, EconomyCar, PremiumCar, MinivanCar
│   │   └── factory/    DriverFactory and the Economy, Premium, Minivan factories
│   ├── patterns/
│   │   ├── decorator/  adapter/  proxy/        Lab 3
│   │   └── state/  observer/  command/         Lab 4
│   ├── legacy/         LegacySmsGateway (third-party stand-in, never modified)
│   ├── pricing/        FareCalculator and the tariffs
│   ├── notification/   NotificationService and the console implementation
│   ├── repository/     DriverRepository and the in-memory Singleton
│   ├── matching/       DriverMatcher and the nearest-driver implementation
│   └── service/        RideBooking, RideService
└── test/taxi/          PatternTests, BehavioralTests
```

## Design notes

- **Open for extension.** A new ride state, a new reaction to ride changes or a new ride action is added by writing new classes only.
- **Depends on abstractions.** The code that uses the patterns works with `RideState`, `RideObserver` and `RideCommand`, never with the concrete classes behind them.
- **Behavior changes at runtime.** Commands are executed and undone while the program runs, transitions depend on the current state, and observers subscribe and unsubscribe at runtime.

See `REPORT.md` for class diagrams, code snippets and test results.

## Author

Cuibari Vladislav, group FAF-243
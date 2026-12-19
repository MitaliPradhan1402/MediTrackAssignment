# Design Decisions

## Package naming
`interface` is a reserved Java keyword, so it cannot be used as a package name. The package is **`com.airtribe.meditrack.interfaces`** instead.

## Entity hierarchy
- `MedicalEntity` (abstract) – ID, creation time, `equals/hashCode` by ID, and a **Template Method** `describe()` that calls the abstract hook `details()`.
- `Person extends MedicalEntity implements Searchable` – shared name/age/phone/email. Constructor chaining with `this(...)`.
- `Doctor`, `Patient extends Person` – call `super(...)` and override `details()` / `getSearchableText()`.
- `Appointment extends MedicalEntity` – `Comparable` by date/time.

## Encapsulation & validation
All fields are private. Setters delegate to `Validator`, so the rules live in one place. Invalid input raises the unchecked `InvalidDataException`. Parse errors are chained as its cause.

## Cloning
- `Patient.shallowCopy()` uses `super.clone()`, so the history list is shared.
- `Patient.clone()` is a deep copy that creates a new history list.
- `Appointment.clone()` deep-copies the nested `Patient`. `Doctor` is reference data and stays shared.

## Immutability
`BillSummary` is a `final` class with only `final` fields and no setters. It is thread-safe by construction.

## Enums
`Specialization` (with symptom keywords for the AI helper), `AppointmentStatus`, and `Bill.BillType`.

## Design patterns
| Pattern | Where |
|---------|-------|
| Singleton (eager) | `IdGenerator` |
| Singleton (lazy, double-checked) | `AppConfig` |
| Factory | `Bill.create(BillType, …)` returns `Bill`, `FollowUpBill`, or `SeniorCitizenBill` |
| Strategy | `Bill.BillingStrategy` lambdas (`NO_DISCOUNT`, `SENIOR_DISCOUNT`, `FOLLOW_UP_DISCOUNT`) |
| Template Method | `MedicalEntity.describe()` / `details()` |
| Observer | `AppointmentService.AppointmentListener`: console notifications on confirm/cancel, plus reminders |

## Polymorphism
- Overloading: `PatientService.searchPatient(int id)`, `searchPatient(String name)`, `searchPatient(int minAge, int maxAge)`.
- Overriding + dynamic dispatch: `Bill.generateBill()` is overridden in subclasses. `AppointmentService.generateBill` calls it through a `Bill` reference.

## Storage
`DataStore<T extends MedicalEntity>` is generic and wraps a `HashMap` (ID lookup) and an `ArrayList` (order). Its methods are synchronized. It is `Iterable`, and its iterator works on a snapshot.

## Concurrency
`AtomicInteger` counters in `IdGenerator`, synchronized `DataStore`, a `CopyOnWriteArrayList` of listeners, and a daemon `Timer`/`TimerTask` for reminders.

## Persistence (Bonus A)
`CSVUtil` writes and reads CSV with try-with-resources and `String.split(",")`. Commas are stripped from free text. Appointments are also saved as a Java-serialized backup (`appointments.ser`). Running with `--loadData` loads the CSVs at startup.

## Bonus features implemented
A (File I/O), B (Design Patterns), C (AI helper), D (Streams & Lambdas).

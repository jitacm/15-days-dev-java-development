![ParcelTrace illustration](assets/images/parceltrace-banner.png)

# ParcelTrace

**Book shipments and review each handoff**

![Java 21 · BigDecimal and event history · Intermediate](assets/images/stack.svg)

[Build](#compilation-and-execution) · [Menu](#how-to-use) · [Algorithms](#algorithms-and-business-logic) · [Tests](#testing-instructions) · [Contributing](CONTRIBUTING.md)

## Project overview

A dispatch clerk can quote a new shipment, trace its last physical scan and follow a failed attempt through redelivery or back to the sender. The local journal gives another operator the same timeline after a restart.

## Problem statement

A last-known city alone cannot explain why a parcel returned to a depot. Every accepted handoff must preserve the prior location and timestamp. Skipping transit or silently overwriting a completed delivery would make that history unreliable.

## Project objectives

Calculate a traceable charge before committing a booking. Keep operational events separate from contact details. Recover each shipment by replaying its events.

## Real-world applications

Distribution hubs use similar histories for customer enquiries, handoff audits and failed-delivery follow-up. The prices and contact records here are fictional.

## Learning outcomes

Compare exact decimal arithmetic with binary floating point. Trace how an enum restricts transitions and how a failed file write leaves a live record unchanged.

## Technology stack

| Technology | Purpose | Implementation |
|---|---|---|
| Java 21 | Standalone terminal | Main delegates to ConsoleUI |
| BigDecimal | Quote delivery charges | Dispatch.price rounds once with HALF_UP |
| LocalDateTime | Order handoffs | Event stores the scan time without a zone |
| Java file I/O | Local data | data/rates.txt and shipment journal |

## Core Java concepts

Dispatch indexes Shipment records. Shipment.with creates a replacement timeline. Stage.allows controls each step and InvalidStatusException reports rejected updates. Store writes a complete journal before the map is changed.

## System architecture

```mermaid
flowchart TD
    User[Terminal] --> Main --> ConsoleUI
    ConsoleUI --> Input
    ConsoleUI --> Dispatch
    Dispatch --> Model["Stage, Event, Shipment"]
    Dispatch --> Store --> Journal[CSV events]
    Dispatch --> Rates[Pricing file]
```

Main launches ConsoleUI. Input reads complete lines and validates numeric menu choices. The console invokes Dispatch and presents the results. The domain records below carry the data across those boundaries.

## Application workflow

```mermaid
flowchart TD
A[Enter shipment] --> B[Quote fee and assign ID]
B --> C[BOOKED]
C --> D[DISPATCHED]
D --> E[IN_TRANSIT]
E --> F[OUT_FOR_DELIVERY]
F --> G[DELIVERED]
F --> H[DELIVERY_FAILED]
H -->|attempts left| F
H --> I[RETURNING]
I --> J[RETURNED]
```

## UML class diagram

```mermaid
classDiagram
direction TB
class Main {
    +main()
}
class Event {
    +LocalDateTime time
    +Stage status
    +String location
    +String note
}
class Shipment {
    +String id
    +String sender
    +String phone
    +String receiver
    +String mobile
    +String source
    +String destination
    +BigDecimal kg
    +BigDecimal km
    +String type
    +BigDecimal fee
    +List history
    +current()
    +attempts()
    +with()
}
class Stage {
    BOOKED
    DISPATCHED
    IN_TRANSIT
    OUT_FOR_DELIVERY
    DELIVERED
    DELIVERY_FAILED
    RETURNING
    RETURNED
    +allows()
}
class Dispatch {
    -Map shipments
    -Store store
    -Properties rates
    -int maxAttempts
    -int last
    +price()
    +find()
    +all()
    +book()
    +nextStages()
    +move()
}
class InvalidStatusException
class ConsoleUI {
    -Input in
    -Dispatch desk
    +run()
}
class Input {
    -Scanner scanner
    +read()
    +text()
    +id()
    +number()
    +confirm()
}
class Store {
    -Path file
    -List rows
    +lock()
    +entries()
    +append()
}
Main --> ConsoleUI
ConsoleUI --> Input
ConsoleUI --> Dispatch
Dispatch --> Store
Dispatch --> Shipment
Dispatch ..> InvalidStatusException
Shipment *-- Event
Event --> Stage
Main ..> Store
```

Selected fields and operations are shown. Parameters, nested types and generic arguments are abbreviated.

## Data models

Shipment identifiers are PT followed by digits. Contact numbers remain strings to preserve leading zeros. The first Event is BOOKED at the source. An optional blank note becomes a dash. Fees retain their booking-time value.

| Record | Component | Type |
|---|---|---|
| Event | time | `LocalDateTime` |
| Event | status | `Stage` |
| Event | location | `String` |
| Event | note | `String` |
| Shipment | id | `String` |
| Shipment | sender | `String` |
| Shipment | phone | `String` |
| Shipment | receiver | `String` |
| Shipment | mobile | `String` |
| Shipment | source | `String` |
| Shipment | destination | `String` |
| Shipment | kg | `BigDecimal` |
| Shipment | km | `BigDecimal` |
| Shipment | type | `String` |
| Shipment | fee | `BigDecimal` |
| Shipment | history | `List<Event>` |

## Project directory structure

```text
ParcelTrace/
.gitignore
CONTRIBUTING.md
README.md
assets/
    images/
        parceltrace-banner.png
        stack.svg
data/
    rates.txt
    shipments.csv
docs/
    session.md
output/
    .gitkeep
sources.txt
src/
    Main.java
    models/
        Event.java
        Shipment.java
        Stage.java
    services/
        Dispatch.java
        InvalidStatusException.java
    ui/
        ConsoleUI.java
    utils/
        Input.java
        Store.java
tests/
    Checks.java
```

## File-by-file guide

| Source file | Responsibility |
|---|---|
| [Main.java](src/Main.java) | Set locale, open the terminal session and handle startup errors. |
| [Event.java](src/models/Event.java) | A location and status recorded at a local time. |
| [Shipment.java](src/models/Shipment.java) | Booking details and the append-only handoff sequence. |
| [Stage.java](src/models/Stage.java) | Legal courier handoffs, including a retry or a return after failed delivery. |
| [Dispatch.java](src/services/Dispatch.java) | Validate journal entries before committing them and index shipments by ID. |
| [InvalidStatusException.java](src/services/InvalidStatusException.java) | A rejected handoff leaves the previous shipment intact. |
| [ConsoleUI.java](src/ui/ConsoleUI.java) | Render the console, prompt for values and dispatch validated menu choices. |
| [Input.java](src/utils/Input.java) | Line-oriented prompts shared by the menu and its actions. |
| [Store.java](src/utils/Store.java) | Keep the original samples separate and publish complete journals by atomic replacement. |
| [Checks.java](tests/Checks.java) | Standalone regression checks in a temporary workspace. |

## Implemented features

- **Register New Parcel** — Enter the sender and ten digits, then receiver and ten digits. Supply origin, destination, kg, km and STANDARD or EXPRESS. Record the printed ID.
- **Track Parcel** — Enter PT10001 to inspect both contacts, the quote and the complete event history. The last row is the current location. Delivery attempts are shown against the limit.
- **Update Shipment Status** — Enter a tracking ID. After a failed delivery, choose another attempt or a return. Only a return is offered once the attempt limit is reached. Type an allowed status exactly as displayed, a location and optional remarks. Confirm with y.
- **View All Shipments** — Compare origins, destinations, current stages and INR charges across bookings.
- **View Shipment Summary** — Inspect the registered count, counts per current state and sum of all fees.

## Prerequisites

Use a JDK 21 installation with java and javac on PATH. Run `java -version` and `javac -version` in a terminal. Use Windows PowerShell or Command Prompt, a Linux shell or macOS Terminal. Git is needed for cloning. IntelliJ IDEA, VS Code and Eclipse are optional.

## Installation guide

```sh
git clone https://github.com/jitacm/15-days-dev-java-development.git
cd 15-days-dev-java-development
cd ParcelTrace
```

For the ZIP distribution, extract the archive, open a terminal in the directory containing the five folders and run `cd ParcelTrace`. Check that `sources.txt`, `src` and `data` are visible.

## Compilation and execution

**Windows PowerShell**

```powershell
javac -encoding UTF-8 -d out "@sources.txt"
java -cp out Main
```

**Windows Command Prompt, Linux and macOS**

```sh
javac -encoding UTF-8 -d out @sources.txt
java -cp out Main
```

The argument file names every application source. The compiler creates out with classes in matching packages. Main is in the default package. Launch from the project directory so data resolves correctly.

## IDE setup

Set the working directory to ParcelTrace and select JDK 21.

- **IntelliJ IDEA** — Open the project folder, mark src as Sources Root and run Main.
- **VS Code** — Use Java language support to run src/Main.java or use the terminal commands above.
- **Eclipse** — Create a Java project from this location, set src as a source folder, choose JavaSE-21 and run Main as a Java Application.

## How to use

Press Enter after each value. After each operation the menu returns. At confirmation prompts only y or Y accepts.

| Number | Command | Procedure |
|---|---|---|
| 1 | Register New Parcel | Enter the sender and ten digits, then receiver and ten digits. Supply origin, destination, kg, km and STANDARD or EXPRESS. Record the printed ID. |
| 2 | Track Parcel | Enter PT10001 to inspect both contacts, the quote and the complete event history. The last row is the current location. |
| 3 | Update Shipment Status | Enter a tracking ID. Type an allowed status exactly as displayed, a location and optional remarks. Confirm with y. |
| 4 | View All Shipments | Compare origins, destinations, current stages and INR charges across bookings. |
| 5 | View Shipment Summary | Inspect the registered count, counts per current state and sum of all fees. |
| 6 | Exit | Return to the terminal. |

## Sample input and output

[Full input and captured terminal session](docs/session.md). Here are selected output blocks with repeated menus removed. Redirected input does not echo. Timing and local timestamps vary.

```text
Choice: Enter an integer from 1 to 6.
Choice: Tracking ID: Action declined: Unknown tracking ID.

Choice: Sender: Sender phone: Receiver: Receiver phone: From: To: Weight kg: Distance km: STANDARD or EXPRESS: Booked PT10016 | INR 182.00

Choice: Tracking ID: Current: BOOKED | Allowed: [DISPATCHED]
New status: Location: Remarks (optional): Record event [y/N]: Recorded Event[time=2026-12-29T14:42:27.216678530, status=DISPATCHED, location=Nagpur, note=Gate A]

Choice: Tracking ID: PT10016 | Mira 0000000001 to Tara 0000000002
Nagpur to Wardha | 2 kg | 100 km | EXPRESS | INR 182.00
2026-12-29T14:42:27.167885656 BOOKED            Nagpur          Registered
2026-12-29T14:42:27.216678530 DISPATCHED        Nagpur          Gate A

Choice: Registered: 16
BOOKED             3
DISPATCHED         4
IN_TRANSIT         3
OUT_FOR_DELIVERY   2
DELIVERED          2
DELIVERY_FAILED    2
RETURNING          0
RETURNED           0
Total INR 9371.00

Choice: Goodbye.
```

## Algorithms and business logic

The demonstration rate is INR 50 plus 20 per kg plus 0.50 per km. EXPRESS adds 30 percent to the subtotal. For 2 kg over 100 km, 50 + 40 + 50 gives INR 140.00 or INR 182.00 express. Edit data/rates.txt before launching to change base, weight, distance or expressPercent. Earlier fees are read from the journal. DELIVERED and RETURNED events are terminal.

Each OUT_FOR_DELIVERY event counts as one delivery attempt. `maxAttempts` in data/rates.txt sets the limit, from 1 to 99, and is 3 when the line is missing. After the last failed attempt the parcel can only move to RETURNING and then RETURNED. The limit applies to new events and not to stored ones, so a journal still opens after the limit is lowered. A return does not change the fee. The current time must not precede the last scan.

```text
fee = base + kg * weightRate + km * distanceRate
if express then fee = fee * (1 + expressPercent / 100)
round fee to two places
if previous stage allows next stage and time is ordered
    save the journal then publish the updated shipment
```

## Java collections usage

A LinkedHashMap maps tracking IDs to shipments in registration order. Each update copies a list of events so callers cannot change its prior state.

## Time and space complexity

With n shipments, h events on one shipment and j total journal rows, lookup averages O(1), history display O(h) and the overview O(n). A save copies O(j + h) bounded rows and events. Replay can take O(j²) when all events extend the same history. Retained space is O(j).

## Sample data

Fifteen initial bookings cover five city pairs. In data/shipments.csv a B row contains ID, sender, phone, receiver, mobile, origin, destination, kg, km, service, fee and ISO local timestamp. An M row contains ID, timestamp, stage, location and note. The files are UTF-8 with no header or quoted fields.

Example from [shipments.csv](data/shipments.csv)

```text
B,PT10001,Asha,0000000000,Om,0000000020,Nagpur,Pune,0.5,710,STANDARD,415.00,2025-10-01T08:00
B,PT10002,Nila,0000000001,Asha,0000000021,Mumbai,Delhi,1.0,1400,EXPRESS,1001.00,2025-10-02T08:00
M,PT10002,2025-10-02T10:00,DISPATCHED,Mumbai,Scan 1
```

## File storage and persistence

The first successful change creates output/shipments.csv from the sample plus the change. Later launches prefer that file. New IDs follow the largest stored suffix. A session file lock excludes a second console in the same folder. A temporary replacement requires local atomic move support. Back up the journal before moving it to restore the sample.

## Input validation

Use positive decimals with up to seven whole and three fractional digits. Ten ASCII digits are required per phone. Avoid commas in names, locations and remarks.

## Exception handling

Invalid stage names, time reversal and missing IDs return to the menu. A damaged journal stops initialization with the offending line so it cannot be silently overwritten.

## Testing instructions

Compile the application first. Run these commands in the same folder. Checks uses temporary files for writes and leaves the examples intact. A failed assertion exits with an error.

```sh
javac -encoding UTF-8 -cp out -d out tests/Checks.java
java -cp out Checks
```

For manual verification, use a fresh copy for each sequence and compare the output with the expected observation. Enter means a blank line.

| Input sequence | Expected observation |
|---|---|
| 2 → PT10001 | The initial record shows Nagpur, BOOKED and INR 415.00. |
| 3 → PT10006 → OUT_FOR_DELIVERY → Mumbai → Retry → y | The failed delivery accepts another attempt. Search PT10006 after restart. |
| 3 → PT10012 → RETURNING → Delhi → Enter → y, then 3 → PT10012 → RETURNED → Mumbai → Enter → y | The parcel is closed. Choosing 3 → PT10012 again shows `Returned to sender. Tracking closed.` |


[Full terminal replay](docs/session.md)

## Troubleshooting

| Symptom | What to check |
|---|---|
| Command unavailable | Set JAVA_HOME to the JDK 21 root and add its bin folder to PATH. Reopen the terminal. |
| Compilation error | Check javac -version and use the supplied sources.txt. Quote the argument file in PowerShell. |
| Main cannot load | Compile before running and pass out as the classpath from ParcelTrace. |
| Missing data | Check the working directory, spelling and case of the input paths. Restore original fixtures from a clean copy. |
| Permission error | Use a readable project copy in a writable local folder. Close processes holding the same output files. |
| Input rejected | Use positive decimals with up to seven whole and three fractional digits. Ten ASCII digits are required per phone. Avoid commas in names, locations and remarks. |

## Frequently asked questions

**Why is the fee unchanged after editing prices?**

Rates apply during registration. The B row stores the amount already quoted.

**Why can I no longer choose OUT_FOR_DELIVERY?**

The parcel has used all its delivery attempts. Record RETURNING, or raise maxAttempts in data/rates.txt and restart.

**Can an older copy of ParcelTrace open my journal?**

Only while no parcel has a RETURNING or RETURNED event. Older copies do not know these stages and stop at that line.

**Why did a new location fail?**

The location is recorded with a valid handoff. Check the allowed stage list and local clock.

## Contributing

Read the [development and review workflow](CONTRIBUTING.md).

## Learning resources

[Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/) · [Collections](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html) · [Java learning guides](https://dev.java/learn/) · [Project API reference](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/math/BigDecimal.html)

## Acknowledgements

JIT ACM Student Chapter · 15 Days Dev Challenge 2026 · Java Development Domain

![LogLens illustration](assets/images/loglens-banner.png)

# LogLens

**Inspect service health and error bursts**

![Java 21 · Regex and sliding windows · Intermediate](assets/images/stack.svg)

[Build](#compilation-and-execution) · [Menu](#how-to-use) · [Algorithms](#algorithms-and-business-logic) · [Tests](#testing-instructions) · [Contributing](CONTRIBUTING.md)

## Project overview

A developer can investigate local application logs, compare severity distributions and identify short periods of repeated failures. The report keeps counts and time spans together for review.

## Problem statement

A daily error total hides the difference between occasional timeouts and a concentrated burst. Repeated alerts from adjacent windows can exaggerate a single event. A chronological sweep turns overlapping evidence into one incident.

## Project objectives

Separate malformed input from valid observations. Compare exact message frequencies. Export an auditable summary using a configurable time rule.

## Real-world applications

The utility models release log review, batch processing diagnostics and service incident triage on fictional records.

## Learning outcomes

Practice strict calendar parsing, line-oriented I/O, grouping with maps and a moving left boundary. See why a streaming reader still needs memory when observations are retained for later filtering.

## Technology stack

| Technology | Purpose | Implementation |
|---|---|---|
| Java 21 | Standalone terminal | Main delegates to ConsoleUI |
| BufferedReader and Pattern | Import events | Analysis.parse validates one line at a time |
| Duration and LocalDateTime | Compare timestamps | Analysis.detect maintains an inclusive window |
| Java file I/O | Local data | Log file and rule settings |

## Core Java concepts

Analysis reads and sorts valid Entry records and stores severity counts. Times rejects impossible dates. Incident summarizes a merged span. The same analysis supplies the console and CSV so both use identical counts.

## System architecture

```mermaid
flowchart TD
    User[Terminal] --> Main --> ConsoleUI
    ConsoleUI --> Input
    ConsoleUI --> Analysis
    Analysis --> Model["Entry, Incident"]
    ConsoleUI --> Rules[Rule settings]
    Analysis --> Times
    Analysis --> Disk[Input and CSV report]
```

Main launches ConsoleUI. Input reads complete lines and validates numeric menu choices. The console invokes Analysis and presents the results. The domain records below carry the data across those boundaries.

## Application workflow

```mermaid
flowchart TD
A[Open log] --> B{Valid row}
B -->|No| C[Count malformed]
B -->|Yes| D[Keep parsed entry]
D --> E[Sort timestamps]
E --> F[Filter and count]
E --> G[Slide error window]
G --> H[Merge overlapping spans]
H --> I[Export report]
```

## UML class diagram

```mermaid
classDiagram
direction TB
class Main {
    +main()
}
class Entry {
    +LocalDateTime time
    +Level level
    +String message
}
class Incident {
    +LocalDateTime start
    +LocalDateTime end
    +int count
    +String top
}
class Analysis {
    -List entries
    -List incidents
    -Map errors
    -Map counts
    -int invalid
    -long millis
    +parse()
    +invalid()
    +count()
    +incidents()
    +frequent()
    +filter()
    +summary()
    +export()
}
class ConsoleUI {
    -Input in
    -Analysis data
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
class Times {
    +parse()
}
Main --> ConsoleUI
ConsoleUI --> Input
ConsoleUI --> Analysis
Analysis ..> Times
Analysis --> Entry
Analysis --> Incident
```

Selected fields and operations are shown. Parameters, nested types and generic arguments are abbreviated.

## Data models

Entry.Level accepts INFO, DEBUG, WARN and ERROR. Entries have local times with second precision. Incident.count counts error events over the union of the contributing windows. Its top message is selected by frequency then ascending text.

| Record | Component | Type |
|---|---|---|
| Entry | time | `LocalDateTime` |
| Entry | level | `Level` |
| Entry | message | `String` |
| Incident | start | `LocalDateTime` |
| Incident | end | `LocalDateTime` |
| Incident | count | `int` |
| Incident | top | `String` |

## Project directory structure

```text
LogLens/
.gitignore
CONTRIBUTING.md
README.md
assets/
    images/
        loglens-banner.png
        stack.svg
data/
    application.log
    database.log
    mixed-errors.log
    payment-demo.log
    rules.txt
    server.log
docs/
    session.md
output/
    .gitkeep
sources.txt
src/
    Main.java
    models/
        Entry.java
        Incident.java
    services/
        Analysis.java
    ui/
        ConsoleUI.java
    utils/
        Input.java
        Times.java
tests/
    Checks.java
```

## File-by-file guide

| Source file | Responsibility |
|---|---|
| [Main.java](src/Main.java) | Set locale, open the terminal session and handle startup errors. |
| [Entry.java](src/models/Entry.java) | One validated local timestamp, severity and message. |
| [Incident.java](src/models/Incident.java) | Union of overlapping qualifying windows of errors. |
| [Analysis.java](src/services/Analysis.java) | Read one line at a time, count failures and coalesce overlapping bursts. |
| [ConsoleUI.java](src/ui/ConsoleUI.java) | Render the console, prompt for values and dispatch validated menu choices. |
| [Input.java](src/utils/Input.java) | Line-oriented prompts shared by the menu and its actions. |
| [Times.java](src/utils/Times.java) | Strict local timestamp conversion. |
| [Checks.java](tests/Checks.java) | Standalone regression checks in a temporary workspace. |

## Implemented features

- **Load Log File** — Press Enter for data/mixed-errors.log or supply a .log or .txt path. Loading another file replaces the analysis.
- **View Analysis Summary** — Compare total, valid and malformed counts. Percentages use valid rows only.
- **Filter Log Entries** — Enter severity, keyword, inclusive start and end. Press Enter to omit any field. Use 2026-12-29 10:13:00 for a sample start.
- **View Frequent Errors** — Read exact trimmed ERROR messages ordered by count descending then text.
- **Detect Incidents** — Review merged spans with start, end, error count and leading message.
- **Export CSV Report** — Write output/report.csv and confirm with y before overwriting.

## Prerequisites

Use a JDK 21 installation with java and javac on PATH. Run `java -version` and `javac -version` in a terminal. Use Windows PowerShell or Command Prompt, a Linux shell or macOS Terminal. Git is needed for cloning. IntelliJ IDEA, VS Code and Eclipse are optional.

## Installation guide

```sh
git clone https://github.com/jitacm/15-days-dev-java-development.git
cd 15-days-dev-java-development
cd LogLens
```

For the ZIP distribution, extract the archive, open a terminal in the directory containing the five folders and run `cd LogLens`. Check that `sources.txt`, `src` and `data` are visible.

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

Set the working directory to LogLens and select JDK 21.

- **IntelliJ IDEA** — Open the project folder, mark src as Sources Root and run Main.
- **VS Code** — Use Java language support to run src/Main.java or use the terminal commands above.
- **Eclipse** — Create a Java project from this location, set src as a source folder, choose JavaSE-21 and run Main as a Java Application.

## How to use

Press Enter after each value. After each operation the menu returns. At confirmation prompts only y or Y accepts.

| Number | Command | Procedure |
|---|---|---|
| 1 | Load Log File | Press Enter for data/mixed-errors.log or supply a .log or .txt path. Loading another file replaces the analysis. |
| 2 | View Analysis Summary | Compare total, valid and malformed counts. Percentages use valid rows only. |
| 3 | Filter Log Entries | Enter severity, keyword, inclusive start and end. Press Enter to omit any field. Use 2026-12-29 10:13:00 for a sample start. |
| 4 | View Frequent Errors | Read exact trimmed ERROR messages ordered by count descending then text. |
| 5 | Detect Incidents | Review merged spans with start, end, error count and leading message. |
| 6 | Export CSV Report | Write output/report.csv and confirm with y before overwriting. |
| 7 | Exit | Return to the terminal. |

## Sample input and output

[Full input and captured terminal session](docs/session.md). Here are selected output blocks with repeated menus removed. Redirected input does not echo. Timing and local timestamps vary.

```text
Choice: Enter an integer from 1 to 7.
Choice: Action declined: Load a file first.

Choice: Log path (Enter for data/mixed-errors.log): Rows 480 | Valid 476 | Invalid 4 | 47 ms
INFO        264   55.46%
DEBUG        86   18.07%
WARN         87   18.28%
ERROR        39    8.19%
Top error: Worker exception: "retry", queue full=29
Incidents: 2

Choice: Rows 480 | Valid 476 | Invalid 4 | 47 ms
INFO        264   55.46%
DEBUG        86   18.07%
WARN         87   18.28%
ERROR        39    8.19%
Top error: Worker exception: "retry", queue full=29
Incidents: 2

Choice: Leave any filter blank. Dates: YYYY-MM-DD HH:mm:ss
Level: Keyword: Start: End: Matches: 3
2026-12-29 10:13:30 ERROR  Worker exception: "retry", queue full
2026-12-29 10:13:40 ERROR  Worker exception: "retry", queue full
2026-12-29 10:13:50 ERROR  Worker exception: "retry", queue full

Choice:     29  Worker exception: "retry", queue full
    10  Request timeout

Choice: 2026-12-29T10:13:20 to 2026-12-29T10:16:20 | 19 errors | Worker exception: "retry", queue full
2026-12-29T10:54 to 2026-12-29T10:57 | 14 errors | Worker exception: "retry", queue full

Choice: Saved output/report.csv

Choice: Goodbye.
```

## Algorithms and business logic

data/rules.txt specifies threshold=10 and minutes=5. More than ten errors qualify, including events exactly five minutes apart. Valid entries are sorted by local time, so input need not be ordered. The left pointer discards older errors. Qualifying windows sharing any error are merged. A merged span can exceed five minutes. The threshold is fictional.

```text
sort valid entries by timestamp
for each error at right
    advance left while the time gap exceeds the window
    if count exceeds threshold
        extend the active span when it shares an event
        otherwise finish the prior span and start another
count messages in each completed span
```

## Java collections usage

An ArrayList retains parsed entries. An EnumMap stores severity counts. HashMap groups exact messages. Sorting the groups provides stable tie handling.

## Time and space complexity

For n rows with bounded message length, e errors and u distinct errors, parsing averages O(n), timestamp sorting O(n log n), detection O(e) expected and frequency ordering O(u log u). Filtering scans O(n). Stored entries and counts occupy O(n + u). Raw lines are read individually.

## Sample data

Each of application.log, database.log, server.log, payment-demo.log and mixed-errors.log contains 480 synthetic rows. The format is YYYY-MM-DD HH:mm:ss [LEVEL] message. Four malformed rows per file exercise rejection. The application sample is quiet while mixed-errors has two qualifying bursts.

Example from [mixed-errors.log](data/mixed-errors.log)

```text
2026-12-29 10:00:00 [INFO] Application started
2026-12-29 10:00:10 [DEBUG] Processing batch 1
2026-12-29 10:00:20 [WARN] High memory usage
```

## File storage and persistence

Import does not edit the log. The active analysis lives in memory. output/report.csv stores metric, count, percent, start, end and message. Empty columns are inapplicable. Message fields are double-quoted and embedded quotes doubled. Read external messages as plain text when opening CSV files.

## Input validation

Use a positive integer threshold and 1 to 1440 minutes. Severity is normalized to uppercase and keyword matching ignores case. Start must not follow end. A blank message is malformed.

## Exception handling

A bad timestamp or severity counts as a malformed row. Missing files, invalid rules and unavailable export folders produce an error without terminating the console. Empty logs have zero percentages.

## Testing instructions

Compile the application first. Run these commands in the same folder. Checks uses temporary files for writes and leaves the examples intact. A failed assertion exits with an error.

```sh
javac -encoding UTF-8 -cp out -d out tests/Checks.java
java -cp out Checks
```

For manual verification, use a fresh copy for each sequence and compare the output with the expected observation. Enter means a blank line.

| Input sequence | Expected observation |
|---|---|
| 1 → Enter → 5 | The default file has 476 valid rows, four malformed rows and two incidents. |
| 1 → data/application.log → 5 | The console reports no incidents. |


[Full terminal replay](docs/session.md)

## Troubleshooting

| Symptom | What to check |
|---|---|
| Command unavailable | Set JAVA_HOME to the JDK 21 root and add its bin folder to PATH. Reopen the terminal. |
| Compilation error | Check javac -version and use the supplied sources.txt. Quote the argument file in PowerShell. |
| Main cannot load | Compile before running and pass out as the classpath from LogLens. |
| Missing data | Check the working directory, spelling and case of the input paths. Restore original fixtures from a clean copy. |
| Permission error | Use a readable project copy in a writable local folder. Close processes holding the same output files. |
| Input rejected | Use a positive integer threshold and 1 to 1440 minutes. Severity is normalized to uppercase and keyword matching ignores case. Start must not follow end. A blank message is malformed. |

## Frequently asked questions

**Why did ten errors produce no incident?**

The rule is strictly greater than ten.

**Does every message have to match?**

Detection counts all ERROR entries. Identical message grouping is a separate operation.

## Contributing

Read the [development and review workflow](CONTRIBUTING.md).

## Learning resources

[Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/) · [Collections](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html) · [Java learning guides](https://dev.java/learn/) · [Project API reference](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Duration.html)

## Acknowledgements

JIT ACM Student Chapter · 15 Days Dev Challenge 2026 · Java Development Domain
## Custom Incident Detection

LogLens supports custom incident detection without changing the original
configured incident results.

Users can choose:
- **Error Threshold:** Minimum number of ERROR entries required to qualify.
- **Time Window:** Time interval in minutes used to detect error bursts.

### How to use

1. Load a log file.
2. Select menu option `7. Custom Incident Detection`.
3. Enter the desired error threshold.
4. Enter the time window in minutes.
5. View the detected incidents and their details.

### Validation

- Error threshold must be a positive integer.
- Time window must be between 1 and 1440 minutes.
- Invalid custom rules are rejected.
- Custom detection does not overwrite the original incident results.

### Testing

Additional automated checks cover:
- Custom threshold detection.
- Exclusive threshold behaviour.
- Invalid threshold rejection.
- Invalid time-window rejection.
- Preservation of original incident results.
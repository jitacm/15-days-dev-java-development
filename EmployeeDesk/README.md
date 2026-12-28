![EmployeeDesk banner](assets/banner.svg)

# EmployeeDesk

**Employee record management**

![Java, JDK 17, Windows, Linux and macOS](assets/badges.svg)

## Table of Contents

- [Project Overview](#project-overview) · [Problem Statement](#problem-statement) · [Project Objectives](#project-objectives)
- [Real-World Applications](#real-world-applications) · [Learning Outcomes](#learning-outcomes) · [Technology Stack](#technology-stack)
- [Core Java Concepts](#core-java-concepts) · [System Architecture](#system-architecture) · [Application Workflow](#application-workflow)
- [UML Class Diagram](#uml-class-diagram) · [Data Models](#data-models) · [Project Folder Structure](#project-folder-structure)
- [File-by-File Explanation](#file-by-file-explanation) · [Existing Features](#existing-features) · [Installation Guide](#installation-guide)
- [Compilation Instructions](#compilation-instructions) · [IDE Setup](#ide-setup) · [How to Use](#how-to-use)
- [Sample Input and Output](#sample-input-and-output) · [Algorithms and Business Logic](#algorithms-and-business-logic) · [Java Collections Usage](#java-collections-usage)
- [Time and Space Complexity](#time-and-space-complexity) · [Sample Data](#sample-data) · [Exception Handling](#exception-handling)
- [Testing Instructions](#testing-instructions) · [Contribution Opportunities](#contribution-opportunities) · [Future Enhancements](#future-enhancements)
- [Known Limitations](#known-limitations) · [Troubleshooting](#troubleshooting) · [Frequently Asked Questions](#frequently-asked-questions)
- [Contributing](#contributing) · [Learning Resources](#learning-resources) · [Acknowledgements](#acknowledgements)

## Project Overview

A personnel desk needs to answer two different questions quickly. Who works on a team, and what monthly salary belongs to a particular staff number? EmployeeDesk keeps the directory compact and shows salary separately. Register staff and look up job titles or monthly pay.

## Problem Statement

Paper records make it easy to confuse employees who share a name. Assign a stable number at registration and use that number for a lookup or confirmed designation change.

## Project Objectives

- Register a complete hire before allocating a number
- Keep monthly pay separate from the directory
- Check headcount after onboarding

## Real-World Applications

HR induction exercises, departmental rosters and mock payroll enquiries.

## Learning Outcomes

Trace a linear search, parse a calendar date and distinguish an object's identity from its mutable job title.

## Technology Stack

| Technology | Purpose | Usage |
|---|---|---|
| Core Java 17 | Application logic | EmployeeService |
| Scanner | Terminal input | Read complete lines before parsing |
| LocalDate | Domain logic | Check joining dates against the local calendar |
| Java Collections | Session storage | ArrayList&lt;Employee&gt; |

## Core Java Concepts

Constructors assemble the objects below. Private fields keep record state inside each model. EmployeeService uses the collections described below to coordinate changes. InputHelper catches numeric conversion errors and repeats the prompt.

```java
BigDecimal salary = in.positive("Monthly salary (INR)", 2).setScale(2);
```

IDs start at 1001. Ten initial appends leave 1011 available. The service compares each stored ID to the requested number and stops at the first match. An update changes only the matching title. Salary accepts positive values with at most two decimal places.

## System Architecture

Main owns the Scanner and dispatches numbered actions. InputHelper supplies validated values. EmployeeService reads those values, finds or creates domain objects and prints a response. The CSV is a reference fixture. The service creates the initial objects in Java. Editing or removing this file has no effect on startup.

- `Employee` — One staff record with a changeable job title.

## Application Workflow

```mermaid
flowchart TD
    A[Load ten employees] --> B{Menu action}
    B -->|Register| C[Validate fields and allocate ID]
    B -->|Find or edit| D[Scan for staff number]
    D --> E{Found}
    E -->|Yes| F[Show details or confirm title change]
    E -->|No| G[Report missing employee]
    B -->|Directory| H[List or count staff]
```

## UML Class Diagram

```mermaid
classDiagram
    direction TB
    Main --> EmployeeService : runs
    Main --> InputHelper : creates
    class Main {
        +main() void
    }
    class Employee {
        -int id
        -String name
        -String department
        -String designation
        -BigDecimal salary
        -String contact
        -LocalDate joined
        +setDesignation() void
    }
    class EmployeeService {
        -InputHelper in
        -ArrayList employees
        -int nextId
        +register() void
        +list() void
        +search() void
        +update() void
        +salary() void
        +count() void
    }
    class InputHelper {
        -Scanner scanner
        +text() String
        +number() int
        +positive() BigDecimal
        +digits() String
    }
    EmployeeService --> Employee : registers
    EmployeeService --> InputHelper : validates
```

Methods show names and return types. Parameters, constructors and simple getters are omitted for readability. Collection element types appear in the tables below.

## Data Models

| Class | Field | Java type | Meaning | Example |
|---|---|---|---|---|
| Employee | id | `int` | Staff number | 1001 |
| Employee | name | `String` | Full name | Mira Sen |
| Employee | department | `String` | Team | Design |
| Employee | designation | `String` | Job title | Designer |
| Employee | salary | `BigDecimal` | Monthly INR | 42000.00 |
| Employee | contact | `String` | Phone digits | 0000000001 |
| Employee | joined | `LocalDate` | Start date | 2023-01-10 |

## Project Folder Structure

```text
EmployeeDesk/
    src/Main.java
    src/model/Employee.java
    src/service/EmployeeService.java
    src/util/InputHelper.java
    data/sample_data.csv
    assets/banner.svg
    assets/badges.svg
    tests/TEST_CASES.md
    CONTRIBUTING.md
    README.md
    .gitignore
```

## File-by-File Explanation

| File | Responsibility |
|---|---|
| [src/Main.java](src/Main.java) | Runs the EmployeeDesk terminal session. |
| [src/model/Employee.java](src/model/Employee.java) | One staff record with a changeable job title. |
| [src/service/EmployeeService.java](src/service/EmployeeService.java) | Register staff and look up job titles or monthly pay. |
| [src/util/InputHelper.java](src/util/InputHelper.java) | Reads whole lines so numeric input never leaves a newline behind. |
| [data/sample_data.csv](data/sample_data.csv) | Ten fictional employees with placeholder phone numbers. The staff ID in each row identifies the corresponding seeded object. |
| [assets/banner.svg](assets/banner.svg) | Local project artwork. |
| [assets/badges.svg](assets/badges.svg) | Local technology and platform badges. |
| [tests/TEST_CASES.md](tests/TEST_CASES.md) | Manual scripts and recorded verification. |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Proposals, conventions and review process. |
| [README.md](README.md) | Build and application guide. |
| [.gitignore](.gitignore) | Local build and editor exclusions. |

## Existing Features

- Add employee
- View all employees
- Search employee
- Update designation
- View employee salary
- Employee count

Register staff and look up job titles or monthly pay. Records created during a run live in memory.

## Installation Guide

Install Git and a full JDK 17 distribution, including the compiler. Open a new terminal after installation.

- **Windows** — Add the JDK bin directory to Path in Environment Variables. Open PowerShell and use `where.exe javac` to check resolution.
- **Linux** — Install the JDK 17 development package for your distribution. Check `command -v javac` in a shell.
- **macOS** — Install a JDK 17 package for your processor. Use `/usr/libexec/java_home -v 17` to locate it and put its bin directory on PATH.

Both version checks should identify Java 17. Run these commands from your development directory.

```sh
java -version
javac -version
git clone https://github.com/jitacm/15-days-dev-java-development.git
cd 15-days-dev-java-development
cd EmployeeDesk
```

## Compilation Instructions

Run from the folder containing src and data. The compiler finds imported sources under src and creates out for compiled classes. Main uses the default package. Classes in model, service and util compile into matching subdirectories.

```sh
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

For a stricter build, run the following before testing.

```sh
javac --release 17 -Xlint:all -d out -sourcepath src src/Main.java
java -cp out Main
```

## IDE Setup

An IDE is optional. Use EmployeeDesk as the working directory in every run configuration.

- **IntelliJ IDEA** — Open the folder, set Project SDK to 17, mark src as Sources Root and run Main.
- **Eclipse** — Create a Java project from this existing folder, select JavaSE-17, add src to the build path and run Main as a Java Application.
- **VS Code** — Open the folder with Java language support, configure a Java 17 runtime and run Main.java or use the integrated terminal.

## How to Use

| Choice | Action | What to enter or expect |
|---|---|---|
| 1 | Add employee | Enter name, department, designation, monthly salary, ten contact digits and joining date in YYYY-MM-DD format. |
| 2 | View all employees | Read the directory in registration order. Text wider than its column ends with `...`. Use Search employee for the full value. |
| 3 | Search employee | Supply a numeric ID to see full contact and joining details. |
| 4 | Update designation | Enter an ID and new title. Confirm with 1 or keep the old value with 2. |
| 5 | View employee salary | Enter an ID to read monthly pay in INR. |
| 6 | Employee count | Check the current length of the staff list. |
| 7 | Exit | End the session and discard in-memory changes. |


Try 6 to see ten records. Use 3 with 1001 to find Mira Sen. Use 4 with 1001, Lead Designer and 1, then repeat the lookup. Register a new employee with 1 and verify the count rises to eleven.

## Sample Input and Output

<details>
<summary>Successful session and menu error recovery on JDK 17</summary>

Input lines

```text
1
Ira
IT
Analyst
50100.55
0000000222
2024-02-29
3
1011
7
```

Terminal output with input echo disabled

```text
EmployeeDesk | Employee record management
Register staff and look up job titles or monthly pay.
Session data clears on exit.

-- Main menu --
1. Add employee
2. View all employees
3. Search employee
4. Update designation
5. View employee salary
6. Employee count
7. Exit
Choice: Full name: Department: Designation: Monthly salary (INR): Contact: Joining date (YYYY-MM-DD): Registered employee 1011

-- Main menu --
1. Add employee
2. View all employees
3. Search employee
4. Update designation
5. View employee salary
6. Employee count
7. Exit
Choice: Employee ID: 1011 | Ira | IT | Analyst
Contact: 0000000222 | Joined: 2024-02-29

-- Main menu --
1. Add employee
2. View all employees
3. Search employee
4. Update designation
5. View employee salary
6. Employee count
7. Exit
Choice: Goodbye.
```

Input lines

```text
x
0
99
7
```

Terminal output with input echo disabled

```text
EmployeeDesk | Employee record management
Register staff and look up job titles or monthly pay.
Session data clears on exit.

-- Main menu --
1. Add employee
2. View all employees
3. Search employee
4. Update designation
5. View employee salary
6. Employee count
7. Exit
Choice: Enter a whole number from 1 to 7.
Choice: Enter a whole number from 1 to 7.
Choice: Enter a whole number from 1 to 7.
Choice: Goodbye.
```
</details>

## Algorithms and Business Logic

IDs start at 1001. Ten initial appends leave 1011 available. The service compares each stored ID to the requested number and stops at the first match. An update changes only the matching title. Salary accepts positive values with at most two decimal places.

## Java Collections Usage

| Collection | Operations and rationale |
|---|---|
| `ArrayList<Employee>` | Append in registration order, iterate for lookup and use size for headcount. The list is small and easy to inspect. |

## Time and Space Complexity

For n staff, registration is amortized O(1), counting is O(1), and lookup, salary access by ID, editing and listing are O(n) worst case. Storage is O(n). These estimates assume bounded field lengths and exclude terminal waiting time.

## Sample Data

Ten fictional employees with placeholder phone numbers. The staff ID in each row identifies the corresponding seeded object.

[Sample CSV](data/sample_data.csv) uses the following header and first record.

```csv
id,name,department,designation,salary,contact,joined
1001,Mira Sen,Design,Designer,42000,0000000001,2023-01-10
```

The CSV is a reference fixture. The service creates the initial objects in Java. Editing or removing this file has no effect on startup. Changes entered through the terminal are never written back.

## Exception Handling

Invalid dates such as 2023-02-29 and future dates trigger a retry. A failed lookup returns to the menu and never creates a new record. Blank input is retried. Nonnumeric menu entries and out-of-range choices produce a range hint. Closing standard input ends the session cleanly.

## Testing Instructions

Build with the strict command and launch Main in a fresh process for each row of [the test matrix](tests/TEST_CASES.md). Follow the input order and compare the result with the expected fragments. Record the OS, JDK and any differences. Restart to restore the original sample records.

## Contribution Opportunities

See [the contribution catalogue](CONTRIBUTING.md#contribution-catalogue) for feature behavior, suggested files, OOP, validation, collection design, file handling, performance, testing and documentation work.

- Retire a departed employee after confirmation.
- Move staff between teams without losing pay details.
- Correct a phone number after previewing the change.
- Locate staff using part of a name.

## Future Enhancements

A durable employee directory could support transfers, attendance and department-level salary summaries.

## Known Limitations

IDs restart each launch. A shared terminal offers no access control. Use fictional information only.

## Troubleshooting

| Symptom | Resolution |
|---|---|
| java not recognized | Put the JDK bin directory on PATH and reopen the terminal. |
| javac not recognized | Install a full JDK and check which compiler the shell selects. |
| Package cannot be found | Match the package name and folder case. Compile from the project root with -sourcepath src. |
| ClassNotFoundException | Recompile and run java -cp out Main from the same directory. |
| File path error | The CSV is a reference fixture. The service creates the initial objects in Java. Editing or removing this file has no effect on startup. |
| Input repeats | Invalid dates such as 2023-02-29 and future dates trigger a retry. A failed lookup returns to the menu and never creates a new record. |

## Frequently Asked Questions

**Why do the sample contact numbers start with zeros?**

The numbers are fictional placeholders. Exact digit count is checked, ownership is not verified.

**Does editing a designation change salary?**

No. The operation updates only the selected title.

## Contributing

Use [CONTRIBUTING.md](CONTRIBUTING.md) for the fork workflow, coding practices and review checklist. Multiple ideas and improvements across projects are welcome. Your pull request is your submission.

## Learning Resources

- [Java 17 documentation](https://docs.oracle.com/en/java/javase/17/)
- [Java Collections API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/package-summary.html)
- [Objects and classes](https://docs.oracle.com/javase/tutorial/java/concepts/)
- [Files and paths](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/file/Files.html)

## Acknowledgements

JIT ACM Student Chapter · 15 Days Dev Challenge 2026. The Java SE documentation and Java Tutorials are useful references for the programming concepts in this project.

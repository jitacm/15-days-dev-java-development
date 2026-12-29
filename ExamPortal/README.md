![ExamPortal banner](assets/banner.svg)

# ExamPortal

**Local examination simulator**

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

A learner can practice five computer science topics and see a mark immediately. ExamPortal validates a local bank before the first registration and uses a fixed paper so results are reproducible. Register for a ten-question computer science practice paper.

## Problem Statement

A paper questionnaire requires manual marking and gives little feedback on scoring errors. Load a structured answer key, validate every submitted choice and associate the summary with the active student ID.

## Project Objectives

- Validate all thirty prompts at startup
- Show ten questions individually
- Keep results isolated by student ID

## Real-World Applications

Lab practice, revision groups and classroom demonstrations of file validation.

## Learning Outcomes

Read a local CSV with a buffered reader, detect duplicate keys and calculate percentages without integer truncation.

## Technology Stack

| Technology | Purpose | Usage |
|---|---|---|
| Core Java 17 | Application logic | ExamService |
| Scanner | Terminal input | Read complete lines before parsing |
| BufferedReader and Files | Domain logic | Read the local UTF-8 bank and close it even when validation fails |
| Java Collections | Session storage | ArrayList&lt;Question&gt;, HashSet&lt;String&gt; and HashMap |

## Core Java Concepts

Constructors assemble the objects below. Private fields keep record state inside each model. ExamService uses the collections described below to coordinate changes. InputHelper catches numeric conversion errors and repeats the prompt.

```java
return correct * 100.0 / total;
```

The first ten rows form the paper. A correct answer earns one mark and a wrong answer earns zero. Incorrect = total − correct. Percentage = 100 × correct ÷ total. Seven correct answers give 7/10 and 70.00%. Invalid letters do not consume questions.

## System Architecture

Main owns the Scanner and dispatches numbered actions. InputHelper supplies validated values. ExamService reads those values, finds or creates domain objects and prints a response. The application reads this file at startup. Run from the project root.

- `Student` — Registered learner for the session.
- `Question` — One prompt and its four choices.
- `Exam` — The fixed practice paper.
- `Result` — Submitted answers and marks for the current learner.

## Application Workflow

```mermaid
flowchart TD
    A[Read local bank] --> B{Valid file}
    B -->|No| C[Explain file error and exit]
    B -->|Yes| D[Register or select student]
    D --> E{Attempt recorded}
    E -->|Yes| F[View saved result]
    E -->|No| G[Show next prompt]
    G --> H{Ten valid answers}
    H -->|No| G
    H -->|Yes| I[Compute and store score]
```

## UML Class Diagram

```mermaid
classDiagram
    direction TB
    Main --> ExamService : runs
    Main --> InputHelper : creates
    class Main {
        +main() void
    }
    class Exam {
        -String id
        -String title
        -ArrayList questions
        +maximum() int
        +question() Question
    }
    class Question {
        -String id
        -String subject
        -String prompt
        -StringArray options
        -String answer
    }
    class Result {
        -String studentId
        -Exam exam
        -ListString answers
        +isCorrect() boolean
        +incorrect() int
        +percentage() double
        +bySubject() Map
    }
    class Student {
        -String id
        -String name
        -String department
    }
    class ExamService {
        -InputHelper in
        -Exam exam
        -HashMap students
        -HashMap results
        -Student current
        +load() void
        +register() void
        +details() void
        +instructions() void
        +start() void
        +result() void
        +review() void
    }
    class InputHelper {
        -Scanner scanner
        +text() String
        +number() int
    }
    ExamService --> Student : registers
    ExamService --> Exam : conducts
    Exam *-- Question : presents
    ExamService --> Result : saves
    Result ..> Student : studentId
    ExamService --> InputHelper : reads
```

Methods show names and return types. Parameters, constructors and simple getters are omitted for readability. Collection element types appear in the tables below.

## Data Models

| Class | Field | Java type | Meaning | Example |
|---|---|---|---|---|
| Student | id | `String` | Student reference | S1 |
| Student | name | `String` | Full name | Ira Singh |
| Student | department | `String` | Study area | CSE |
| Question | id | `String` | Question reference | Q01 |
| Question | subject | `String` | Topic | Java |
| Question | prompt | `String` | Question text | Which keyword declares a class? |
| Question | options | `String[]` | Choices | A through D |
| Question | answer | `String` | Answer key | B |
| Exam | id | `String` | Paper reference | CS1 |
| Exam | title | `String` | Paper name | CS practice |
| Exam | questions | `ArrayList<Question>` | Paper items | Q01 to Q10 |
| Result | studentId | `String` | Learner reference | S1 |
| Result | exam | `Exam` | Paper that was answered | CS1 |
| Result | answers | `List<String>` | Submitted letters in paper order | B, A, D |

## Project Folder Structure

```text
ExamPortal/
    src/Main.java
    src/model/Exam.java
    src/model/Question.java
    src/model/Result.java
    src/model/Student.java
    src/service/ExamService.java
    src/util/InputHelper.java
    data/sample_data.csv
    assets/banner.svg
    assets/badges.svg
    tests/ReviewTest.java
    tests/TEST_CASES.md
    CONTRIBUTING.md
    README.md
    .gitignore
```

## File-by-File Explanation

| File | Responsibility |
|---|---|
| [src/Main.java](src/Main.java) | Runs the ExamPortal terminal session. |
| [src/model/Exam.java](src/model/Exam.java) | The fixed practice paper. |
| [src/model/Question.java](src/model/Question.java) | One prompt and its four choices. |
| [src/model/Result.java](src/model/Result.java) | Submitted answers, total marks and marks by subject. |
| [src/model/Student.java](src/model/Student.java) | Registered learner for the session. |
| [src/service/ExamService.java](src/service/ExamService.java) | Register for a ten-question computer science practice paper. |
| [src/util/InputHelper.java](src/util/InputHelper.java) | Reads whole lines so numeric input never leaves a newline behind. |
| [data/sample_data.csv](data/sample_data.csv) | Thirty original questions across Java, networks, operating systems, DBMS and data structures. Use eight unquoted comma-separated fields with no embedded commas. IDs must be unique, options nonempty and keys uppercase A through D. |
| [assets/banner.svg](assets/banner.svg) | Local project artwork. |
| [assets/badges.svg](assets/badges.svg) | Local technology and platform badges. |
| [tests/ReviewTest.java](tests/ReviewTest.java) | Automated checks for the answer review. |
| [tests/TEST_CASES.md](tests/TEST_CASES.md) | Manual scripts and recorded verification. |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Proposals, conventions and review process. |
| [README.md](README.md) | Build and application guide. |
| [.gitignore](.gitignore) | Local build and editor exclusions. |

## Existing Features

- Register student
- View student details
- Examination instructions
- Start examination
- View latest result
- Review answers and marks by subject

Register for a ten-question computer science practice paper. Records created during a run live in memory.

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
cd ExamPortal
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

An IDE is optional. Use ExamPortal as the working directory in every run configuration.

- **IntelliJ IDEA** — Open the folder, set Project SDK to 17, mark src as Sources Root and run Main.
- **Eclipse** — Create a Java project from this existing folder, select JavaSE-17, add src to the build path and run Main as a Java Application.
- **VS Code** — Open the folder with Java language support, configure a Java 17 runtime and run Main.java or use the integrated terminal.

## How to Use

| Choice | Action | What to enter or expect |
|---|---|---|
| 1 | Register student | Enter a student ID, name and department. Reusing an ID selects that record. |
| 2 | View student details | Inspect the active student. |
| 3 | Examination instructions | Read answer and scoring rules. |
| 4 | Start examination | Submit ten letters individually. Lowercase is accepted. |
| 5 | View latest result | Read correct and incorrect counts, marks and percentage for the selected ID. |
| 6 | Exit | End the session and discard in-memory changes. |
| 7 | Review answers | Compare each answer with the key and see marks by subject. Available after the exam. |


Register S1, Ira and CSE. Read option 3 and start with 4. Submit A through D choices at the prompts. Use 5 to review the result. Register a different ID to switch learners.

Part of a review looks like this. One learner's review shows the answer key, so clear the screen before another learner starts.

```text
1. [Java] Which keyword introduces a Java class declaration?
   Your answer A. new | Wrong
   Correct answer B. class
```

## Sample Input and Output

<details>
<summary>Successful session and menu error recovery on JDK 17</summary>

Input lines

```text
1
S1
Ira
CSE
4
B
A
D
C
A
C
B
D
B
A
6
```

Terminal output with input echo disabled

```text
ExamPortal | Local examination simulator
Register for a ten-question computer science practice paper.
Session data clears on exit.
Questions loaded: 30

-- Main menu --
1. Register student
2. View student details
3. Examination instructions
4. Start examination
5. View latest result
6. Exit
7. Review answers
Choice: Student ID: Name: Department: Registered S1

-- Main menu --
1. Register student
2. View student details
3. Examination instructions
4. Start examination
5. View latest result
6. Exit
7. Review answers
Choice: CS1 | CS practice
10 questions. Enter A, B, C or D. Answers are final.
Correct +1, incorrect 0. One attempt per student ID per session.

1. [Java] Which keyword introduces a Java class declaration?
A. new
B. class
C. import
D. void
Answer: 
2. [Networks] Which service looks up an IP address for a host name?
A. DNS
B. FTP
C. SMTP
D. NTP
Answer: 
3. [OS] Which component chooses the next ready process to run?
A. Linker
B. Loader
C. Compiler
D. CPU scheduler
Answer: 
4. [DBMS] Which SQL clause filters rows before grouping?
A. ORDER BY
B. HAVING
C. WHERE
D. FROM
Answer: 
5. [Structures] Which structure returns the most recently pushed entry first?
A. Stack
B. FIFO queue
C. Set
D. Graph
Answer: 
6. [Java] What does 9 / 2 evaluate to with Java int operands?
A. 4.5
B. 5
C. 4
D. 0
Answer: 
7. [Networks] Which transport provides a reliable ordered byte stream?
A. UDP
B. TCP
C. IP
D. ARP
Answer: 
8. [OS] What is a running instance of a program called?
A. File
B. Page
C. Directory
D. Process
Answer: 
9. [DBMS] Which constraint identifies each row uniquely and disallows nulls?
A. DEFAULT
B. PRIMARY KEY
C. CHECK alone
D. FOREIGN KEY alone
Answer: 
10. [Structures] Which algorithm repeatedly halves a sorted array search interval?
A. Binary search
B. Linear scan
C. Bubble sort
D. DFS
Answer: Student S1 | Correct 10 | Incorrect 0
Marks 10/10 | 100.00%

-- Main menu --
1. Register student
2. View student details
3. Examination instructions
4. Start examination
5. View latest result
6. Exit
7. Review answers
Choice: Goodbye.
```

Input lines

```text
x
0
99
6
```

Terminal output with input echo disabled

```text
ExamPortal | Local examination simulator
Register for a ten-question computer science practice paper.
Session data clears on exit.
Questions loaded: 30

-- Main menu --
1. Register student
2. View student details
3. Examination instructions
4. Start examination
5. View latest result
6. Exit
7. Review answers
Choice: Enter a whole number from 1 to 7.
Choice: Enter a whole number from 1 to 7.
Choice: Enter a whole number from 1 to 7.
Choice: Goodbye.
```
</details>

## Algorithms and Business Logic

The first ten rows form the paper. A correct answer earns one mark and a wrong answer earns zero. Incorrect = total − correct. Percentage = 100 × correct ÷ total. Seven correct answers give 7/10 and 70.00%. Invalid letters do not consume questions.

## Java Collections Usage

| Collection | Operations and rationale |
|---|---|
| `ArrayList<Question>, HashSet<String> and HashMap` | A list preserves file order. A temporary set detects duplicate question IDs. Separate maps retrieve students and results by ID. |

## Time and Space Complexity

For q bounded-length bank rows, validation takes expected O(q) time and O(q) temporary space. A paper of k questions takes O(k) time. Retained storage is O(k + s) for s students. Result lookup averages O(1). These estimates assume bounded field lengths and exclude terminal waiting time.

## Sample Data

Thirty original questions across Java, networks, operating systems, DBMS and data structures. Use eight unquoted comma-separated fields with no embedded commas. IDs must be unique, options nonempty and keys uppercase A through D.

[Sample CSV](data/sample_data.csv) uses the following header and first record.

```csv
id,subject,prompt,A,B,C,D,answer
Q01,Java,Which keyword introduces a Java class declaration?,new,class,import,void,B
```

The application reads this file at startup. Run from the project root. Changes entered through the terminal are never written back.

## Exception Handling

A missing file, bad header, duplicate question, invalid letter key or fewer than ten rows stops startup with a message. Correct the file and restart. Invalid answers in a running exam are retried. Blank input is retried. Nonnumeric menu entries and out-of-range choices produce a range hint. Closing standard input ends the session cleanly.

## Testing Instructions

Run the automated review checks from the project folder.

```sh
javac --release 17 -Xlint:all -d out -sourcepath src tests/ReviewTest.java
java -cp out ReviewTest
```

Build with the strict command and launch Main in a fresh process for each row of [the test matrix](tests/TEST_CASES.md). Follow the input order and compare the result with the expected fragments. Record the OS, JDK and any differences. For damaged-bank checks work on a copy and restore the CSV before the next run.

## Contribution Opportunities

See [the contribution catalogue](CONTRIBUTING.md#contribution-catalogue) for feature behavior, suggested files, OOP, validation, collection design, file handling, performance, testing and documentation work.

- Draw a varied ten-question paper.
- Practice a selected subject.
- Label questions by difficulty.
- Revisit an earlier prompt.

## Future Enhancements

Topic selection, randomized papers and per-attempt histories could support longer revision sessions.

## Known Limitations

The bank includes the key for local study. Only the first ten questions are served. One result per ID is retained during the session. There is no identity verification.

## Troubleshooting

| Symptom | Resolution |
|---|---|
| java not recognized | Put the JDK bin directory on PATH and reopen the terminal. |
| javac not recognized | Install a full JDK and check which compiler the shell selects. |
| Package cannot be found | Match the package name and folder case. Compile from the project root with -sourcepath src. |
| ClassNotFoundException | Recompile and run java -cp out Main from the same directory. |
| File path error | The application reads this file at startup. Run from the project root. |
| Input repeats | A missing file, bad header, duplicate question, invalid letter key or fewer than ten rows stops startup with a message. Correct the file and restart. Invalid answers in a running exam are retried. |

## Frequently Asked Questions

**Why load thirty rows for a ten-question paper?**

The whole bank is checked for errors even though the fixed paper uses the first ten rows.

**How do I return to my result?**

Use registration with the same ID to select your record, then use option 5.

## Contributing

Use [CONTRIBUTING.md](CONTRIBUTING.md) for the fork workflow, coding practices and review checklist. Multiple ideas and improvements across projects are welcome. Your pull request is your submission.

## Learning Resources

- [Java 17 documentation](https://docs.oracle.com/en/java/javase/17/)
- [Java Collections API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/package-summary.html)
- [Objects and classes](https://docs.oracle.com/javase/tutorial/java/concepts/)
- [Files and paths](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/file/Files.html)

## Acknowledgements

JIT ACM Student Chapter · 15 Days Dev Challenge 2026. The Java SE documentation and Java Tutorials are useful references for the programming concepts in this project.

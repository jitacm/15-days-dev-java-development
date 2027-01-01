![DocSeek illustration](assets/images/docseek-banner.png)

# DocSeek

**Search your local notes by word frequency**

![Java 21 · NIO and inverted indexes · Intermediate to Advanced](assets/images/stack.svg)

[Build](#compilation-and-execution) · [Menu](#how-to-use) · [Algorithms](#algorithms-and-business-logic) · [Tests](#testing-instructions) · [Contributing](CONTRIBUTING.md)

## Project overview

A reader who remembers the contents of a note can retrieve it even after forgetting the filename. DocSeek searches local text and Markdown files and displays the first matching passage.

## Problem statement

Repeated scans of a growing notes folder waste time and a filename alone cannot distinguish documents in separate courses. A relative path and per-word posting table make repeat searches practical.

## Project objectives

Index readable files without modifying them. Make ranking reproducible. Keep an inspectable snapshot that can be loaded after restarting.

## Real-world applications

Students can locate revision material, a research group can browse field notes and an office can search local procedure documents without a network connection.

## Learning outcomes

Trace how a FileVisitor discovers paths, a Unicode regex produces tokens and a comparator resolves equal scores. Compare the cost of constructing an index with querying its postings.

## Technology stack

| Technology | Purpose | Implementation |
|---|---|---|
| Java 21 | Standalone terminal | Main delegates to ConsoleUI |
| Files.walkFileTree | Discover notes | Index.scan skips links and unsupported formats |
| Pattern and Streams | Normalize terms | Text.tokens extracts runs of letters and numbers |
| Java file I/O | Local data | Text files and saved TSV index |

## Core Java concepts

Index stores the root and a relative path per document. Text supplies the same normalization for documents and queries. Hit carries the path, number of matched distinct terms and relevance score. Original files are read again for display.

## System architecture

```mermaid
flowchart TD
    User[Terminal] --> Main --> ConsoleUI
    ConsoleUI --> Input
    ConsoleUI --> Index
    Index --> Model["Hit"]
    Index --> Text
    Index --> Disk[Local files and TSV]
```

Main launches ConsoleUI. Input reads complete lines and validates numeric menu choices. The console invokes Index and presents the results. The domain records below carry the data across those boundaries.

## Application workflow

```mermaid
flowchart TD
A[Select root] --> B[Scan paths]
B --> C[Read and tokenize]
C --> D[Build and save postings]
D --> E[Search terms]
F[Load snapshot] --> E
E --> G[Rank union of hits]
G --> H[Show snippets and preview]
```

## UML class diagram

```mermaid
classDiagram
direction TB
class Main {
    +main()
}
class Hit {
    +String path
    +int matched
    +int score
}
class Index {
    -Path root
    -List docs
    -Map postings
    -int skipped
    -long millis
    +scan()
    +directory()
    +count()
    +frequency()
    +read()
    +build()
    +search()
    +snippet()
    +stats()
    +save()
    +load()
}
class ConsoleUI {
    -Input in
    -Path folder
    -Path file
    -Index index
    -List hits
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
class Text {
    +tokens()
}
Main --> ConsoleUI
ConsoleUI --> Input
ConsoleUI --> Index
Index ..> Text
Index --> Hit
```

Selected fields and operations are shown. Parameters, nested types and generic arguments are abbreviated.

## Data models

A Hit path is relative to the selected root. matched counts unique query terms present. score is the total number of occurrences of those terms. Index keeps a nested map from token to path to positive frequency.

| Record | Component | Type |
|---|---|---|
| Hit | path | `String` |
| Hit | matched | `int` |
| Hit | score | `int` |

## Project directory structure

```text
DocSeek/
.gitignore
CONTRIBUTING.md
README.md
assets/
    images/
        docseek-banner.png
        stack.svg
data/
    documents/
        Business/
            Cost-Planning.md
            Customer-Research.txt
            Project-Management.txt
            Retail-Operations.md
            Service-Operations.txt
        ComputerScience/
            Computer-Networks.txt
            Data-Structures.txt
            Database-Management.md
            Java-Programming.md
            Operating-Systems.txt
        Engineering/
            Cloud-Computing.txt
            Renewable-Energy.md
            Sensor-Design.txt
            Software-Engineering.md
            Water-Distribution.md
        General/
            Campus-Gardens.md
            Community-Library.txt
            Digital-Communication.txt
            Public-Transport.md
            Study-Methods.txt
        Research/
            Data-Quality.txt
            Energy-Research.md
            Experimental-Design.md
            Field-Notes.txt
            Research-Archives.md
docs/
    session.md
output/
    .gitkeep
sources.txt
src/
    Main.java
    models/
        Hit.java
    services/
        Index.java
    ui/
        ConsoleUI.java
    utils/
        Input.java
        Text.java
tests/
    Checks.java
```

## File-by-file guide

| Source file | Responsibility |
|---|---|
| [Main.java](src/Main.java) | Set locale, open the terminal session and handle startup errors. |
| [Hit.java](src/models/Hit.java) | A ranked relative document reference with distinct match count. |
| [Index.java](src/services/Index.java) | Directory snapshot with relative references and an inverted frequency table. |
| [ConsoleUI.java](src/ui/ConsoleUI.java) | Render the console, prompt for values and dispatch validated menu choices. |
| [Input.java](src/utils/Input.java) | Line-oriented prompts shared by the menu and its actions. |
| [Text.java](src/utils/Text.java) | Split Unicode letter and number runs and discard common function words. |
| [Checks.java](tests/Checks.java) | Standalone regression checks in a temporary workspace. |

## Implemented features

- **Scan Document Directory** — Enter a folder path without shell quotes or press Enter for data/documents. The scan counts candidates and clears the active search.
- **Build Search Index** — Build from the selected folder or the default on first launch. Confirm replacement of an existing index with y.
- **Search Documents** — Try Java queue, solar energy or document research. Read the relative path, term count, score and snippet.
- **Preview Document** — Type a displayed result number to read up to 600 characters.
- **View Index Statistics** — Check readable document count, searchable tokens, distinct words, skipped entries, elapsed milliseconds and the ten leading terms.
- **Load Saved Index** — Read output/index.tsv and make its root active. Use option 2 to rescan after edits.

## Prerequisites

Use a JDK 21 installation with java and javac on PATH. Run `java -version` and `javac -version` in a terminal. Use Windows PowerShell or Command Prompt, a Linux shell or macOS Terminal. Git is needed for cloning. IntelliJ IDEA, VS Code and Eclipse are optional.

## Installation guide

```sh
git clone https://github.com/jitacm/15-days-dev-java-development.git
cd 15-days-dev-java-development
cd DocSeek
```

For the ZIP distribution, extract the archive, open a terminal in the directory containing the five folders and run `cd DocSeek`. Check that `sources.txt`, `src` and `data` are visible.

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

Set the working directory to DocSeek and select JDK 21.

- **IntelliJ IDEA** — Open the project folder, mark src as Sources Root and run Main.
- **VS Code** — Use Java language support to run src/Main.java or use the terminal commands above.
- **Eclipse** — Create a Java project from this location, set src as a source folder, choose JavaSE-21 and run Main as a Java Application.

## How to use

Press Enter after each value. After each operation the menu returns. At confirmation prompts only y or Y accepts.

| Number | Command | Procedure |
|---|---|---|
| 1 | Scan Document Directory | Enter a folder path without shell quotes or press Enter for data/documents. The scan counts candidates and clears the active search. |
| 2 | Build Search Index | Build from the selected folder or the default on first launch. Confirm replacement of an existing index with y. |
| 3 | Search Documents | Try Java queue, solar energy or document research. Read the relative path, term count, score and snippet. |
| 4 | Preview Document | Type a displayed result number to read up to 600 characters. |
| 5 | View Index Statistics | Check readable document count, searchable tokens, distinct words, skipped entries, elapsed milliseconds and the ten leading terms. |
| 6 | Load Saved Index | Read output/index.tsv and make its root active. Use option 2 to rescan after edits. |
| 7 | Exit | Return to the terminal. |

## Sample input and output

[Full input and captured terminal session](docs/session.md). Here are selected output blocks with repeated menus removed. Redirected input does not echo. Timing and local timestamps vary.

```text
Choice: Enter an integer from 1 to 7.
Choice: Directory (Enter for sample): Action declined: Choose a readable directory.

Choice: Directory (Enter for sample): Candidates: 25. Build with option 2.

Choice: Saved documents: 25

Choice: Search words:   1  Java-Programming.md | terms 1 | score 4
ComputerScience/Java-Programming.md
Java Programming | Notes on Java collections A Java application reads a
  2  Data-Structures.txt | terms 1 | score 3
ComputerScience/Data-Structures.txt
Data Structures | Notes on queue design A print room handles jobs from several classes. A first-in 
  3  Cloud-Computing.txt | terms 1 | score 1
Engineering/Cloud-Computing.txt
ed pool of workers. A burst in one queue can consume the capacity needed by another service. The first dist

Choice: Result: Java Programming | Notes on Java collections

A Java application reads attendance events and prints a roster of distinct students. A list preserves duplicate arrivals while a set removes repeated identifiers.

The first distinction is between the number of distinct student keys and the number of check-in events. They answer different questions. A Java hash map can link every student to an event count. Iteration order depends on the chosen collection, so a sorted report needs an explicit rule.

Consider a student who checks in twice. How would that affect the number of distinct student keys? St

Choice: Root ./data/documents
Documents 25 | Words 2913 | Unique 871 | Skipped 0 | 52 ms
assumption           50
different            43
what                 40
between              39
first                38
comparison           37
describe             36
notes                34
would                32
if                   31

Choice: Loaded documents: 25

Choice: Goodbye.
```

## Algorithms and business logic

Punctuation and whitespace separate runs of Unicode letters or numbers. Tokens are lowercased with Locale.ROOT. Text.STOP removes common words. Search uses OR over distinct terms. A document with Java twice and queue once scores three for java queue java. Highest score wins, then ascending relative path. Snippets retain source wording with collapsed whitespace.

```text
for document in readable files
    for token in normalized text
        increment postings[token][relativePath]
for token in distinct normalized query
    add each posting count to its document score
sort by descending score and ascending path
```

## Java collections usage

A nested HashMap avoids scanning absent words. A HashSet deduplicates query terms and an ArrayList retains references including empty documents.

## Time and space complexity

Let b be input characters, p distinct term-document pairs, d files, q query characters, k visited postings and h hits. Indexing averages O(b + d) with bounded paths. Ranking averages O(q + k + h log h). Snippet display adds the cost of reading hit files. Stored space is O(p + d) plus vocabulary text. Building also needs the largest document and its tokens.

## Sample data

Twenty-five UTF-8 notes cover ComputerScience, Engineering, Business, Research and General. Each note starts with a subject and contains a worked context and a short observation exercise. Empty readable documents count toward the file total.

Example from [Java-Programming.md](data/documents/ComputerScience/Java-Programming.md)

```text
Java Programming | Notes on Java collections

A Java application reads attendance events and prints a roster of distinct students. A list preserves duplicate arrivals while a set removes repeated identifiers.
```

## File storage and persistence

output/index.tsv begins with the absolute root and a second line of skipped count and build milliseconds separated by a tab. D rows contain relative paths. W rows contain token, relative path and frequency. Only the index is saved. Snippets and previews read the current file. Keep the snapshot private because it contains paths and words. Rebuild after moving the folder.

## Input validation

Choose a readable directory without symbolic links. Only regular .txt and .md files qualify, ignoring extension case. Empty queries are rejected and stop-word-only searches produce no hits.

## Exception handling

Unreadable content is skipped during the build. A vanished source is reported during display. Invalid roots and malformed snapshots return to the menu. Rebuilding refreshes stale scores.

## Testing instructions

Compile the application first. Run these commands in the same folder. Checks uses temporary files for writes and leaves the examples intact. A failed assertion exits with an error.

```sh
javac -encoding UTF-8 -cp out -d out tests/Checks.java
java -cp out Checks
```

For manual verification, use a fresh copy for each sequence and compare the output with the expected observation. Enter means a blank line.

| Input sequence | Expected observation |
|---|---|
| 1 → Enter → 2 → 3 → Java queue | The sample index contains 25 documents. Java-Programming.md scores four. |
| 6 → 3 → solar → 4 → 1 | The saved index provides a ranked hit and a readable preview. |


[Full terminal replay](docs/session.md)

## Troubleshooting

| Symptom | What to check |
|---|---|
| Command unavailable | Set JAVA_HOME to the JDK 21 root and add its bin folder to PATH. Reopen the terminal. |
| Compilation error | Check javac -version and use the supplied sources.txt. Quote the argument file in PowerShell. |
| Main cannot load | Compile before running and pass out as the classpath from DocSeek. |
| Missing data | Check the working directory, spelling and case of the input paths. Restore original fixtures from a clean copy. |
| Permission error | Use a readable project copy in a writable local folder. Close processes holding the same output files. |
| Input rejected | Choose a readable directory without symbolic links. Only regular .txt and .md files qualify, ignoring extension case. Empty queries are rejected and stop-word-only searches produce no hits. |

## Frequently asked questions

**Does this search exact phrases?**

Terms are independent and any matching term qualifies.

**Why did a deleted file appear?**

Rankings come from the saved snapshot. Rebuild after source changes.

## Contributing

Read the [development and review workflow](CONTRIBUTING.md).

## Learning resources

[Java 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/) · [Collections](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html) · [Java learning guides](https://dev.java/learn/) · [Project API reference](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html)

## Acknowledgements

JIT ACM Student Chapter · 15 Days Dev Challenge 2026 · Java Development Domain

## Advanced Search and Filtering

DocSeek supports advanced search options:

- **File Type:** Search all supported files, only `.txt`, or only `.md`.
- **Minimum Relevance Score:** Exclude results below a chosen score.
- **Sorting:** Sort results by relevance score or filename.
- **Result Limit:** Set the maximum number of results (1�100).
- **Document Preview:** Preview any result from the filtered search list.

### Advanced Search Workflow

1. Build or load a search index.
2. Select **Advanced Search Documents** from the menu.
3. Enter search words.
4. Choose a file type.
5. Set the minimum relevance score.
6. Choose relevance or filename sorting.
7. Set the maximum number of results.
8. Select a result to preview it.

package ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Properties;
import models.Incident;
import services.Analysis;
import utils.Input;
import utils.Times;

/** Render the console, prompt for values and dispatch validated menu choices. */
public class ConsoleUI {
  private final Input in = new Input();
  private Analysis data;

  public void run() {
    System.out.println("LogLens | Inspect service health and error bursts");

    while (true) {
      System.out.println(
          "\n"
              + "-- LogLens --\n"
              + "1. Load Log File\n"
              + "2. View Analysis Summary\n"
              + "3. Filter Log Entries\n"
              + "4. View Frequent Errors\n"
              + "5. Detect Incidents\n"
              + "6. Export CSV Report\n"
              + "7. Custom Incident Detection\n"
              + "8. Exit");

      int choice = in.number("Choice", 1, 8);

      if (choice == 8) {
        System.out.println("Goodbye.");
        return;
      }

      try {
        action(choice);
      } catch (NoSuchElementException eof) {
        throw eof;
      } catch (Exception problem) {
        System.out.println("Action declined: " + problem.getMessage());
      }
    }
  }

  private void action(int choice) throws Exception {
    switch (choice) {
      case 1 -> {
        String path = in.read("Log path (Enter for data/mixed-errors.log)");
        var rules = new Properties();

        try (var reader = Files.newBufferedReader(Path.of("data/rules.txt"))) {
          rules.load(reader);
        }

        data =
            new Analysis(
                Path.of(path.isEmpty() ? "data/mixed-errors.log" : path),
                Integer.parseInt(rules.getProperty("threshold")),
                Integer.parseInt(rules.getProperty("minutes")));

        data.summary();
      }

      case 2 -> active().summary();

      case 3 -> {
        active();

        System.out.println("Leave any filter blank. Dates: YYYY-MM-DD HH:mm:ss");

        var hits =
            data.filter(
                in.read("Level").toUpperCase(Locale.ROOT),
                in.read("Keyword"),
                time("Start", LocalDateTime.MIN),
                time("End", LocalDateTime.MAX));

        System.out.println("Matches: " + hits.size());

        for (var entry : hits)
          System.out.printf(
              "%s %-6s %s%n",
              Times.FORMAT.format(entry.time()),
              entry.level(),
              entry.message());
      }

      case 4 -> {
        var list = active().frequent();

        if (list.isEmpty()) System.out.println("No errors.");

        for (var entry : list)
          System.out.printf("%6d  %s%n", entry.getValue(), entry.getKey());
      }

      case 5 -> {
        var list = active().incidents();

        if (list.isEmpty()) System.out.println("No incidents.");

        printIncidents(list);
      }

      case 6 -> {
        active();

        Path path = Path.of("output/report.csv");

        if (Files.exists(path) && !in.confirm("Overwrite report")) return;

        data.export(path);
        System.out.println("Saved " + path);
      }

      case 7 -> {
        active();

        System.out.println("\n-- Custom Incident Detection --");

        int threshold = in.number("Error threshold", 1, 100000);
        int minutes = in.number("Time window in minutes", 1, 1440);

        var custom = data.detectIncidents(threshold, minutes);

        System.out.println("\nCustom Detection Results");
        System.out.println("Threshold: " + threshold);
        System.out.println("Time window: " + minutes + " minutes");
        System.out.println("Incidents found: " + custom.size());

        printIncidents(custom);
      }
    }
  }

  private void printIncidents(java.util.List<Incident> incidents) {
    for (var incident : incidents)
      System.out.printf(
          "%s to %s | %d errors | %s%n",
          incident.start(),
          incident.end(),
          incident.count(),
          incident.top());
  }

  private Analysis active() {
    if (data == null)
      throw new IllegalArgumentException("Load a file first.");

    return data;
  }

  private LocalDateTime time(String label, LocalDateTime fallback) {
    String value = in.read(label);

    return value.isEmpty() ? fallback : Times.parse(value);
  }
}
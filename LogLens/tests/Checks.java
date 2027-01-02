import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Comparator;
import models.Entry;
import services.Analysis;
import utils.Times;

public class Checks {
  static int passed;

  static void check(boolean value, String title) {
    if (!value) throw new AssertionError(title);
    System.out.println("PASS " + title);
    passed++;
  }

  interface Attempt {
    void run() throws Exception;
  }

  static void rejects(Attempt a, String title) throws Exception {
    try {
      a.run();
    } catch (IllegalArgumentException | IOException expected) {
      check(true, title);
      return;
    }
    throw new AssertionError(title);
  }

  public static void main(String[] args) throws Exception {
    Path tmp = Files.createTempDirectory("checks");

    try {
      String prefix = "2026-12-29 10:00:00 ";
      String error = prefix + "[ERROR] A, \"B\"";

      check(Analysis.parse(error) != null, "parse");

      check(
          Analysis.parse("bad") == null
              && Analysis.parse("2026-02-30 10:00:00 [INFO] test") == null,
          "invalid lines");

      var file = tmp.resolve("a.log");

      Files.writeString(
          file,
          "bad\n" + (error + "\n").repeat(10)
              + prefix + "[DEBUG] Next\n");

      var a = new Analysis(file, 10, 5);

      check(
          a.count(Entry.Level.DEBUG) == 1 && a.invalid() == 1,
          "classification");

      check(a.incidents().isEmpty(), "threshold exclusive");

      check(
          a.filter("", "nEXT", LocalDateTime.MIN, LocalDateTime.MAX).size() == 1,
          "keyword");

      check(
          a.filter(
              "ERROR",
              "",
              Times.parse(prefix.strip()),
              Times.parse(prefix.strip())).size() == 10,
          "time inclusive");

      check(a.frequent().getFirst().getValue() == 10, "frequency");

      Files.writeString(
          file,
          ("2026-12-29 10:05:00 [ERROR] C\n").repeat(3),
          StandardOpenOption.APPEND);

      var b = new Analysis(file, 10, 5);

      check(
          b.incidents().size() == 1 && b.incidents().getFirst().count() == 13,
          "overlap");

      var report = tmp.resolve("report.csv");

      b.export(report);

      check(
          Files.readString(report).contains("\"A, \"\"B\"\"\""),
          "CSV escaping");

      rejects(
          () -> b.filter("", "", LocalDateTime.MAX, LocalDateTime.MIN),
          "reversed range");

      // Custom incident detection tests.
      var custom = b.detectIncidents(12, 5);

      check(
          custom.size() == 1 && custom.getFirst().count() == 13,
          "custom threshold detection");

      check(
          b.detectIncidents(13, 5).isEmpty(),
          "custom threshold exclusive");

      rejects(
          () -> b.detectIncidents(0, 5),
          "reject invalid custom threshold");

      rejects(
          () -> b.detectIncidents(10, 1441),
          "reject invalid custom time window");

      check(
          b.incidents().size() == 1,
          "custom detection preserves original incidents");

      System.out.println("Passed " + passed);

    } finally {
      try (var paths = Files.walk(tmp)) {
        for (Path p : paths.sorted(Comparator.reverseOrder()).toList())
          Files.delete(p);
      }
    }
  }
}
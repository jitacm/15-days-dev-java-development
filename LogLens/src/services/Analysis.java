package services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import models.Entry;
import models.Incident;
import utils.Times;

/** Read log entries, count failures and detect overlapping error bursts. */
public class Analysis {
  private static final Pattern LINE =
      Pattern.compile("^(.{19}) \\[(INFO|DEBUG|WARN|ERROR)\\] (.+)$");

  private final List<Entry> entries = new ArrayList<>();
  private final List<Incident> incidents = new ArrayList<>();
  private final Map<String, Integer> errors = new HashMap<>();
  private final Map<Entry.Level, Integer> counts = new EnumMap<>(Entry.Level.class);
  private int invalid;
  private long millis;

  public static Entry parse(String line) {
    var m = LINE.matcher(line);
    if (!m.matches() || m.group(3).isBlank()) return null;
    try {
      return new Entry(
          Times.parse(m.group(1)), Entry.Level.valueOf(m.group(2)), m.group(3).strip());
    } catch (DateTimeParseException bad) {
      return null;
    }
  }

  public Analysis(Path file, int threshold, int minutes) throws IOException {
    validateRules(threshold, minutes);

    if (!file.toString().matches("(?i).+\\.(log|txt)"))
      throw new IOException("Use .log or .txt");

    long start = System.nanoTime();

    try (var reader = Files.newBufferedReader(file)) {
      String line;

      while ((line = reader.readLine()) != null) {
        var entry = parse(line);

        if (entry == null) {
          invalid++;
          continue;
        }

        entries.add(entry);
        counts.merge(entry.level(), 1, Integer::sum);

        if (entry.level() == Entry.Level.ERROR)
          errors.merge(entry.message(), 1, Integer::sum);
      }
    }

    entries.sort(Comparator.comparing(Entry::time));
    incidents.addAll(detectIncidents(threshold, minutes));
    millis = (System.nanoTime() - start) / 1000000;
  }

  private static void validateRules(int threshold, int minutes) {
    if (threshold < 1 || minutes < 1 || minutes > 1440)
      throw new IllegalArgumentException(
          "Use positive threshold and window of 1 to 1440 minutes.");
  }

  public int invalid() {
    return invalid;
  }

  public int count(Entry.Level level) {
    return counts.getOrDefault(level, 0);
  }

  public List<Incident> incidents() {
    return List.copyOf(incidents);
  }

  public List<Incident> detectIncidents(int threshold, int minutes) {
    validateRules(threshold, minutes);

    var result = new ArrayList<Incident>();
    var list = entries.stream()
        .filter(e -> e.level() == Entry.Level.ERROR)
        .toList();

    int left = 0;
    int first = -1;
    int last = -1;

    for (int right = 0; right < list.size(); right++) {
      while (Duration.between(list.get(left).time(), list.get(right).time()).getSeconds()
          > minutes * 60L) {
        left++;
      }

      if (right - left + 1 <= threshold) continue;

      if (first < 0 || left > last) {
        if (first >= 0) recordSpan(list, first, last, result);
        first = left;
      }

      last = right;
    }

    if (first >= 0) recordSpan(list, first, last, result);

    return List.copyOf(result);
  }

  private void recordSpan(
      List<Entry> list, int first, int last, List<Incident> result) {

    var freq = new HashMap<String, Integer>();
    String top = "";
    int best = 0;

    for (int i = first; i <= last; i++) {
      String message = list.get(i).message();
      int n = freq.merge(message, 1, Integer::sum);

      if (n > best || n == best && message.compareTo(top) < 0) {
        best = n;
        top = message;
      }
    }

    result.add(
        new Incident(
            list.get(first).time(),
            list.get(last).time(),
            last - first + 1,
            top));
  }

  public List<Map.Entry<String, Integer>> frequent() {
    return errors.entrySet().stream()
        .sorted(
            Map.Entry.<String, Integer>comparingByValue()
                .reversed()
                .thenComparing(Map.Entry.comparingByKey()))
        .toList();
  }

  public List<Entry> filter(
      String level, String keyword, LocalDateTime start, LocalDateTime end) {

    if (start.isAfter(end))
      throw new IllegalArgumentException("Reversed time range.");

    if (!level.isBlank()) Entry.Level.valueOf(level);

    String key = keyword.toLowerCase(Locale.ROOT);

    return entries.stream()
        .filter(e -> level.isBlank() || e.level().name().equals(level))
        .filter(e -> !e.time().isBefore(start) && !e.time().isAfter(end))
        .filter(e -> e.message().toLowerCase(Locale.ROOT).contains(key))
        .toList();
  }

  private double percentage(Entry.Level level) {
    return entries.isEmpty() ? 0 : 100.0 * count(level) / entries.size();
  }

  public void summary() {
    System.out.printf(
        "Rows %d | Valid %d | Invalid %d | %d ms%n",
        entries.size() + invalid, entries.size(), invalid, millis);

    for (var level : Entry.Level.values())
      System.out.printf(
          "%-7s %7d %7.2f%%%n",
          level, count(level), percentage(level));

    System.out.println(
        "Top error: " + (errors.isEmpty() ? "none" : frequent().getFirst()));

    System.out.println("Incidents: " + incidents.size());
  }

  private static String quote(String value) {
    return "\"" + value.replace("\"", "\"\"") + "\"";
  }

  public void export(Path file) throws IOException {
    Files.createDirectories(file.getParent());

    try (var out = Files.newBufferedWriter(file)) {
      out.write("metric,count,percent,start,end,message\n");
      out.write(
          "valid," + entries.size() + ",,,,\n"
              + "invalid," + invalid + ",,,,\n");

      for (var level : Entry.Level.values())
        out.write(
            level + "," + count(level) + "," + percentage(level) + ",,,\n");

      for (var pair : frequent())
        out.write(
            "error_message," + pair.getValue() + ",,,,"
                + quote(pair.getKey()) + "\n");

      for (var span : incidents)
        out.write(
            "incident," + span.count() + ",,"
                + span.start() + ","
                + span.end() + ","
                + quote(span.top()) + "\n");
    }
  }
}
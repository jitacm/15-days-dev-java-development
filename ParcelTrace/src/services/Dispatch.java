package services;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import models.Event;
import models.Shipment;
import models.Stage;
import utils.Store;

/** Validate journal entries before committing them and index shipments by ID. */
public final class Dispatch {
  private final Map<String, Shipment> shipments = new LinkedHashMap<>();
  private final Store store;
  private final Properties rates = new Properties();
  private final int maxAttempts;
  private int last = 10000;

  public Dispatch(Path file) throws IOException {
    this(file, Path.of("data/rates.txt"));
  }

  /** Load the journal and the settings file that holds the rates and the attempt limit. */
  public Dispatch(Path file, Path settings) throws IOException {
    try (var r = Files.newBufferedReader(settings)) {
      rates.load(r);
    }
    String limit = rates.getProperty("maxAttempts", "3");
    if (!limit.matches("[1-9][0-9]?"))
      throw new IllegalArgumentException("maxAttempts must be a whole number from 1 to 99.");
    maxAttempts = Integer.parseInt(limit);
    store = new Store(file, Path.of("data/shipments.csv"));
    int line = 0;
    for (String entry : store.entries()) {
      line++;
      try {
        apply(entry.split(",", -1), false);
      } catch (RuntimeException e) {
        throw new IOException("Invalid shipment journal line " + line, e);
      }
    }
  }

  private BigDecimal rate(String name) {
    String s = rates.getProperty(name, "");
    if (!s.matches("[0-9]{1,7}([.][0-9]{1,4})?"))
      throw new IllegalArgumentException("Invalid rate: " + name);
    return new BigDecimal(s);
  }

  private BigDecimal positive(String s) {
    if (!s.matches("[0-9]{1,7}([.][0-9]{1,3})?") || new BigDecimal(s).signum() <= 0)
      throw new IllegalArgumentException("Use a positive amount with up to three decimals.");
    return new BigDecimal(s);
  }

  public BigDecimal price(String kg, String km, String type) {
    var value =
        rate("base")
            .add(rate("weight").multiply(positive(kg)))
            .add(rate("distance").multiply(positive(km)));
    if (type.equals("EXPRESS"))
      value = value.multiply(BigDecimal.ONE.add(rate("expressPercent").movePointLeft(2)));
    else if (!type.equals("STANDARD")) throw new IllegalArgumentException("Unknown delivery type");
    return value.setScale(2, RoundingMode.HALF_UP);
  }

  public Shipment find(String id) {
    var s = shipments.get(id);
    if (s == null) throw new IllegalArgumentException("Unknown tracking ID.");
    return s;
  }

  public Collection<Shipment> all() {
    return List.copyOf(shipments.values());
  }

  public Shipment book(
      String sender,
      String phone,
      String receiver,
      String mobile,
      String from,
      String to,
      String kg,
      String km,
      String type)
      throws IOException {
    String id = "PT" + Math.incrementExact(last);
    return apply(
        new String[] {
          "B",
          id,
          sender,
          phone,
          receiver,
          mobile,
          from,
          to,
          kg,
          km,
          type,
          price(kg, km, type).toPlainString(),
          LocalDateTime.now().toString()
        },
        true);
  }

  public int maxAttempts() {
    return maxAttempts;
  }

  /** Stages that can be recorded now. The attempt limit removes a further delivery run. */
  public List<Stage> nextStages(Shipment s) {
    return Arrays.stream(Stage.values())
        .filter(s.current().status()::allows)
        .filter(next -> next != Stage.OUT_FOR_DELIVERY || s.attempts() < maxAttempts)
        .toList();
  }

  /**
   * Record a handoff. The attempt limit is checked here and not while the journal is replayed, so
   * lowering the limit never makes an existing journal unreadable.
   */
  public Shipment move(String id, Stage stage, String place, String note) throws IOException {
    var s = find(id);
    if (s.current().status().allows(stage) && !nextStages(s).contains(stage))
      throw new InvalidStatusException(
          "Attempt limit reached (" + s.attempts() + " of " + maxAttempts + "). Record RETURNING.");
    return apply(
        new String[] {
          "M", id, LocalDateTime.now().toString(), stage.name(), place, note.isBlank() ? "-" : note
        },
        true);
  }

  private Shipment apply(String[] f, boolean save) throws IOException {
    if (Arrays.stream(f).anyMatch(String::isBlank))
      throw new IllegalArgumentException("Empty field");
    String id = f[1];
    Shipment updated;
    if (!id.matches("PT[1-9][0-9]{4,8}")) throw new IllegalArgumentException("Invalid ID");
    int key = Integer.parseInt(id.substring(2));
    if (f[0].equals("B") && f.length == 13) {
      if (shipments.containsKey(id) || !f[3].matches("[0-9]{10}") || !f[5].matches("[0-9]{10}"))
        throw new IllegalArgumentException("Duplicate ID or contact is not ten digits.");
      if (!Set.of("STANDARD", "EXPRESS").contains(f[10]) || !f[11].matches("[0-9]+[.][0-9]{2}"))
        throw new IllegalArgumentException("Invalid charge or service");
      updated =
          new Shipment(
              id,
              f[2],
              f[3],
              f[4],
              f[5],
              f[6],
              f[7],
              positive(f[8]),
              positive(f[9]),
              f[10],
              new BigDecimal(f[11]),
              List.of(new Event(LocalDateTime.parse(f[12]), Stage.BOOKED, f[6], "Registered")));
    } else if (f[0].equals("M") && f.length == 6) {
      var old = find(id);
      var event = new Event(LocalDateTime.parse(f[2]), Stage.valueOf(f[3]), f[4], f[5]);
      if (!old.current().status().allows(event.status())
          || event.time().isBefore(old.current().time()))
        throw new InvalidStatusException(
            "Invalid transition or time from " + old.current().status());
      updated = old.with(event);
    } else throw new IllegalArgumentException("Unknown journal record");
    if (save) store.append(f);
    last = Math.max(last, key);
    shipments.put(id, updated);
    return updated;
  }
}

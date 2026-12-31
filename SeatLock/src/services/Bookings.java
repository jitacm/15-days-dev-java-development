
package services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import models.Ticket;
import models.Train;
import utils.Store;

/** A single monitor protects allocation, queue promotion and journal publication. */
public final class Bookings {
  private final Map<String, Train> timetable = new LinkedHashMap<>();
  private final Map<String, Ticket> tickets = new HashMap<>();
  private final Map<String, String[]> seats = new HashMap<>();
  private final Map<String, Queue<String>> queues = new HashMap<>();
  private final Store store;

  public Bookings(Path file) throws IOException {
    store = new Store(file, Path.of("data/requests.csv"));

    for (String line : Files.readAllLines(Path.of("data/trains.csv"))) {
      var f = line.split(",");
      if (f.length != 8) {
        throw new IOException("Invalid train row.");
      }

      add(
          new Train(
              f[0],
              f[1],
              f[2],
              f[3],
              LocalDate.parse(f[4]),
              LocalTime.parse(f[5]),
              LocalTime.parse(f[6]),
              Integer.parseInt(f[7])));
    }

    if (timetable.isEmpty()) {
      throw new IOException("Empty timetable.");
    }

    for (String row : store.entries()) {
      String[] f = row.split(",", -1);

      if (f.length == 7 && f[0].equals("B") && f[1].equals(next())) {
        allocate(f[2], f[3], Integer.parseInt(f[4]), f[5], f[6], false);
      } else if (f.length == 2 && f[0].equals("C")) {
        release(f[1], false);
      } else {
        throw new IOException("Invalid reservation journal.");
      }
    }
  }

  public Bookings(Train demo) {
    store = null;
    add(demo);
  }

  private void add(Train t) {
    if (t.capacity() < 1
        || t.capacity() > 99
        || timetable.putIfAbsent(t.id(), t) != null) {
      throw new IllegalArgumentException("Duplicate train or invalid capacity.");
    }

    seats.put(t.id(), new String[t.capacity()]);
    queues.put(t.id(), new LinkedList<>());
  }

  public Collection<Train> trains() {
    return List.copyOf(timetable.values());
  }

  public Train train(String id) {
    Train t = timetable.get(id);

    if (t == null) {
      throw new IllegalArgumentException("Unknown train.");
    }

    return t;
  }

  private String next() {
    return "P" + (1001 + tickets.size());
  }

  public synchronized Ticket find(String id) {
    var t = tickets.get(id);

    if (t == null) {
      throw new IllegalArgumentException("Unknown PNR.");
    }

    return t;
  }

  public synchronized List<String> waiting(String id) {
    train(id);
    return List.copyOf(queues.get(id));
  }

  public synchronized String[] layout(String id) {
    train(id);
    return seats.get(id).clone();
  }

  public synchronized Ticket book(
      String id, String name, int age, String phone, String date)
      throws IOException {
    return allocate(id, name, age, phone, date, true);
  }

  private Ticket allocate(
      String id, String name, int age, String phone, String date, boolean save)
      throws IOException {

    if (!train(id).date().toString().equals(date)
        || age < 1
        || age > 120
        || !phone.matches("[0-9]{10}")
        || name.isBlank()) {
      throw new IllegalArgumentException(
          "Check travel date, age (1-120), name and ten-digit contact.");
    }

    String pnr = next();
    String[] row = seats.get(id);
    int index = Arrays.asList(row).indexOf(null);

    if (save && store != null) {
      store.append("B", pnr, id, name, "" + age, phone, date);
    }

    if (index < 0) {
      queues.get(id).add(pnr);
    } else {
      row[index] = pnr;
    }

    var t =
        new Ticket(
            pnr,
            id,
            name,
            age,
            phone,
            index + 1,
            index < 0 ? Ticket.Status.WAITLISTED : Ticket.Status.CONFIRMED);

    tickets.put(pnr, t);
    return t;
  }

  public synchronized String cancel(String pnr) throws IOException {
    return release(pnr, true);
  }

  private String release(String pnr, boolean save) throws IOException {
    Ticket t = find(pnr);

    if (t.status() == Ticket.Status.CANCELLED) {
      throw new IllegalArgumentException("Already cancelled.");
    }

    if (save && store != null) {
      store.append("C", pnr);
    }

    var q = queues.get(t.train());
    tickets.put(pnr, t.change(0, Ticket.Status.CANCELLED));

    if (t.seat() == 0) {
      q.remove(pnr);
      return "Removed from queue.";
    }

    String promoted = q.poll();
    seats.get(t.train())[t.seat() - 1] = promoted;

    if (promoted == null) {
      return "Seat released.";
    }

    tickets.put(
        promoted,
        find(promoted).change(t.seat(), Ticket.Status.CONFIRMED));

    return "Promoted " + promoted;
  }

  /** Return the number of confirmed passengers for a train. */
  public synchronized int confirmed(String id) {
    train(id);

    return (int) Arrays.stream(seats.get(id))
        .filter(java.util.Objects::nonNull)
        .count();
  }

  /** Return the number of seats currently available. */
  public synchronized int available(String id) {
    train(id);

    return (int) Arrays.stream(seats.get(id))
        .filter(java.util.Objects::isNull)
        .count();
  }

  /** Return the percentage of seats currently occupied. */
  public synchronized double occupancy(String id) {
    Train t = train(id);
    return confirmed(id) * 100.0 / t.capacity();
  }
}

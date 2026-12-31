
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import models.Ticket;
import services.Bookings;
import services.Race;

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
      var path = tmp.resolve("tickets.csv");
      var b = new Bookings(path);

      var t = b.book("102", "Hari", 35, "0000000000", "2027-01-05");

      check(t.seat() == 4, "first free");
      check(b.layout("102")[3].equals(t.pnr()), "layout updated");
      check(Arrays.stream(b.layout("101")).noneMatch(Objects::isNull), "full train");

      var w = b.book("101", "Ram", 33, "0000000000", "2027-01-04");

      check(
          w.status() == Ticket.Status.WAITLISTED
              && b.waiting("101").getLast().equals(w.pnr()),
          "FIFO append");

      b.cancel("P1001");

      check(b.find("P1001").status() == Ticket.Status.CANCELLED, "cancel");
      check(b.find("P1021").seat() == 1, "promotion");

      rejects(() -> b.cancel("P1001"), "repeat");
      rejects(() -> b.find("none"), "unknown PNR");

      b.cancel("P1022");

      check(
          new Bookings(path).waiting("101").equals(List.of(w.pnr())),
          "restore queue");

      rejects(
          () -> b.book("101", "Ram", 33, "0000000000", "2027-01-06"),
          "date");

      // Booking statistics dashboard tests.
      check(b.confirmed("102") == 4, "confirmed count");
      check(b.available("102") == 20, "available count");
      check(
          Math.abs(b.occupancy("102") - (4.0 / 24 * 100)) < 0.001,
          "occupancy percentage");

      check(b.confirmed("101") == 20, "full train confirmed count");
      check(b.available("101") == 0, "full train available count");

      rejects(() -> b.confirmed("999"), "unknown train statistics");

      for (int i = 0; i < 20; i++) {
        var result = Race.run();

        if (result.stream().filter(x -> x.seat() == 1).count() != 1
            || result.stream()
                .filter(x -> x.status() == Ticket.Status.WAITLISTED)
                .count() != 4) {
          throw new AssertionError();
        }
      }

      check(b.layout("101")[0].equals("P1021"), "twenty isolated races");

      System.out.println("Passed " + passed);

    } finally {
      try (var paths = Files.walk(tmp)) {
        for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) {
          Files.delete(p);
        }
      }
    }
  }
}

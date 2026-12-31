
package ui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import models.Ticket;
import services.Bookings;
import services.Race;
import utils.Input;

/** Render the console, prompt for values and dispatch validated menu choices. */
public class ConsoleUI {
  private final Input in = new Input();
  private final Bookings desk = new Bookings(Path.of("output/requests.csv"));

  public ConsoleUI() throws IOException {
    System.out.println("Local demonstration data loaded.");
  }

  public void run() {
    System.out.println("SeatLock | Reserve seats and inspect the boarding queue");

    while (true) {
      System.out.println(
          "\n"
              + "-- SeatLock --\n"
              + "1. View Available Trains\n"
              + "2. Check Seat Availability\n"
              + "3. Book Ticket\n"
              + "4. Search Reservation\n"
              + "5. Cancel Ticket\n"
              + "6. View Waiting List\n"
              + "7. Booking Statistics Dashboard\n"
              + "8. Run Concurrent Booking Simulation\n"
              + "9. Exit");

      int choice = in.number("Choice", 1, 9);

      if (choice == 9) {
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
        System.out.println(
            "No.  Service           Route                  Date       Times        Seats");

        for (var t : desk.trains()) {
          System.out.printf(
              "%-4s %-17s %-22s %s %s-%s %3d%n",
              t.id(),
              t.name(),
              t.from() + "-" + t.to(),
              t.date(),
              t.departure(),
              t.arrival(),
              t.capacity());
        }
      }

      case 2 -> {
        String id = in.id("Train");
        var seats = desk.layout(id);

        long free =
            Arrays.stream(seats)
                .filter(Objects::isNull)
                .count();

        System.out.printf(
            "Seats %d | Free %d | Reserved %d | Waiting %d%n",
            seats.length,
            free,
            seats.length - free,
            desk.waiting(id).size());

        System.out.println("Axx available, XX occupied");

        for (int i = 0; i < seats.length; i++) {
          System.out.print(
              seats[i] == null
                  ? "[A%02d] ".formatted(i + 1)
                  : "[ XX] ");

          if (i % 4 == 3) {
            System.out.println();
          }
        }

        System.out.println();
      }

      case 3 -> {
        String id = in.id("Train");

        System.out.println("Scheduled " + desk.train(id).date());

        show(
            desk.book(
                id,
                in.text("Name"),
                in.number("Age", 1, 120),
                in.text("Contact"),
                in.text("Date YYYY-MM-DD")));
      }

      case 4 -> show(desk.find(in.id("PNR")));

      case 5 -> {
        String pnr = in.id("PNR");

        show(desk.find(pnr));

        if (in.confirm("Cancel ticket")) {
          System.out.println("Cancelled. " + desk.cancel(pnr));
        }
      }

      case 6 -> {
        String id = in.id("Train");
        var list = desk.waiting(id);

        if (list.isEmpty()) {
          System.out.println("Queue empty.");
        }

        int pos = 1;

        for (String pnr : list) {
          System.out.printf(
              "%3d  %s  %s%n",
              pos++,
              pnr,
              desk.find(pnr).name());
        }
      }

      case 7 -> showDashboard();

      case 8 -> {
        var result = Race.run();

        System.out.println("Isolated simulation | one seat");

        for (var t : result) {
          System.out.printf(
              "%-12s %-7s %s%n",
              t.name(),
              t.pnr(),
              t.status());
        }

        long wins =
            result.stream()
                .filter(t -> t.seat() > 0)
                .count();

        System.out.println(
            "Confirmed " + wins
                + " | Waiting " + (result.size() - wins));
      }
    }
  }

  /** Display booking statistics for every train. */
  private void showDashboard() {
    System.out.println("\n========== BOOKING STATISTICS ==========");

    System.out.printf(
        "%-8s %-18s %8s %10s %10s %10s%n",
        "Train",
        "Service",
        "Total",
        "Confirmed",
        "Available",
        "Waiting");

    System.out.println(
        "---------------------------------------------------------------");

    int totalSeats = 0;
    int totalConfirmed = 0;
    int totalAvailable = 0;
    int totalWaiting = 0;

    for (var t : desk.trains()) {
      int capacity = t.capacity();
      int confirmed = desk.confirmed(t.id());
      int available = desk.available(t.id());
      int waiting = desk.waiting(t.id()).size();

      totalSeats += capacity;
      totalConfirmed += confirmed;
      totalAvailable += available;
      totalWaiting += waiting;

      System.out.printf(
          "%-8s %-18s %8d %10d %10d %10d%n",
          t.id(),
          t.name(),
          capacity,
          confirmed,
          available,
          waiting);

      System.out.printf(
          "         Occupancy: %.2f%%%n",
          desk.occupancy(t.id()));
    }

    System.out.println(
        "---------------------------------------------------------------");

    double overallOccupancy =
        totalSeats == 0
            ? 0
            : totalConfirmed * 100.0 / totalSeats;

    System.out.printf(
        "%-27s %8d %10d %10d %10d%n",
        "TOTAL",
        totalSeats,
        totalConfirmed,
        totalAvailable,
        totalWaiting);

    System.out.printf(
        "\nOverall occupancy: %.2f%%%n",
        overallOccupancy);

    System.out.println("========================================");
  }

  private void show(Ticket t) {
    System.out.printf(
        "%s | %s | %d | %s%nTrain %s | %s | %s%n",
        t.pnr(),
        t.name(),
        t.age(),
        t.phone(),
        t.train(),
        desk.train(t.train()).date(),
        t.status());

    if (t.seat() > 0) {
      System.out.printf("Seat A%02d%n", t.seat());
    }

    if (t.status() == Ticket.Status.WAITLISTED) {
      System.out.println(
          "Position "
              + (desk.waiting(t.train()).indexOf(t.pnr()) + 1));
    }
  }
}

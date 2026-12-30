
package ui;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.NoSuchElementException;
import models.Shipment;
import models.Stage;
import services.Dispatch;
import utils.Input;

/** Render the console, prompt for values and dispatch validated menu choices. */
public class ConsoleUI {
  private final Input in = new Input();
  private final Dispatch desk = new Dispatch(Path.of("output/shipments.csv"));

  public ConsoleUI() throws IOException {
    System.out.println("Local demonstration data loaded.");
  }

  public void run() {
    System.out.println("ParcelTrace | Book shipments and review each handoff");
    while (true) {
      System.out.println(
          "\n"
              + "-- ParcelTrace --\n"
              + "1. Register New Parcel\n"
              + "2. Track Parcel\n"
              + "3. Update Shipment Status\n"
              + "4. View All Shipments\n"
              + "5. View Shipment Summary\n"
              + "6. Search & Filter Shipments\n"
              + "7. Delivery Performance Analytics\n"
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
        var p =
            desk.book(
                in.text("Sender"),
                in.text("Sender phone"),
                in.text("Receiver"),
                in.text("Receiver phone"),
                in.text("From"),
                in.text("To"),
                in.text("Weight kg"),
                in.text("Distance km"),
                in.id("STANDARD or EXPRESS"));
        System.out.println("Booked " + p.id() + " | INR " + p.fee());
      }
      case 2 -> {
        var p = desk.find(in.id("Tracking ID"));
        System.out.printf(
            "%s | %s %s to %s %s%n%s to %s | %s kg | %s km | %s | INR %s%n",
            p.id(),
            p.sender(),
            p.phone(),
            p.receiver(),
            p.mobile(),
            p.source(),
            p.destination(),
            p.kg(),
            p.km(),
            p.type(),
            p.fee());

        for (var e : p.history()) {
          System.out.printf(
              "%-29s %-17s %-15s %s%n",
              e.time(), e.status(), e.location(), e.note());
        }
      }
      case 3 -> {
        var p = desk.find(in.id("Tracking ID"));
        var choices =
            Arrays.stream(Stage.values())
                .filter(p.current().status()::allows)
                .toList();

        if (choices.isEmpty()) {
          System.out.println("Delivered. Tracking closed.");
          return;
        }

        System.out.println("Current: " + p.current().status() + " | Allowed: " + choices);
        Stage next = Stage.valueOf(in.id("New status"));
        String place = in.text("Location");
        String note = in.read("Remarks (optional)");

        if (in.confirm("Record event")) {
          System.out.println("Recorded " + desk.move(p.id(), next, place, note).current());
        }
      }
      case 4 -> {
        System.out.println("ID        From            To              Status            INR");
        for (var p : desk.all()) {
          printShipment(p);
        }
      }
      case 5 -> {
        var all = desk.all();
        System.out.println("Registered: " + all.size());

        for (Stage stage : Stage.values()) {
          System.out.printf(
              "%-18s %d%n",
              stage,
              all.stream()
                  .filter(p -> p.current().status() == stage)
                  .count());
        }

        System.out.println(
            "Total INR "
                + all.stream()
                    .map(Shipment::fee)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
      }
      case 6 -> searchShipments();
      case 7 -> showDeliveryAnalytics();
    }
  }

  /** Display delivery performance statistics. */
  private void showDeliveryAnalytics() {
    System.out.println("\n-- Delivery Performance Analytics --");

    var all = desk.all();

    System.out.println("Total registered shipments : " + all.size());
    System.out.println("Successfully delivered     : " + desk.deliveredCount());
    System.out.println("Currently active            : " + desk.activeCount());
    System.out.println("Currently delivery failed   : " + desk.failedDeliveryCount());

    System.out.println("\n-- Delivery Attempts --");
    System.out.println("Total delivery attempts     : " + desk.totalDeliveryAttempts());
    System.out.println("Total failed attempts       : " + desk.totalFailedAttempts());

    System.out.println("\n-- Average Delivery Time --");

    var average = desk.averageDeliveryTime();

    if (average.isPresent()) {
      Duration duration = average.get();
      long hours = duration.toHours();
      long minutes = duration.toMinutesPart();

      System.out.println("Average time from booking to delivery:");
      System.out.println(hours + " hours " + minutes + " minutes");
    } else {
      System.out.println("Not available: no successfully delivered shipments.");
    }

    System.out.println("\nAnalytics generated successfully.");
  }

  /** Collect optional filters and display matching shipments. */
  private void searchShipments() {
    System.out.println("\n-- Search & Filter Shipments --");
    System.out.println("Search by ID, sender, receiver, source or destination.");
    String query = in.read("Search text (blank for all)");

    System.out.println("\nAvailable statuses:");
    System.out.println("ALL, " + Arrays.toString(Stage.values()));
    String statusText = in.id("Status filter");

    Stage status = null;
    if (!statusText.equals("ALL")) {
      try {
        status = Stage.valueOf(statusText);
      } catch (IllegalArgumentException invalid) {
        System.out.println("Invalid status. Search cancelled.");
        return;
      }
    }

    System.out.println("\nDelivery types: ALL, STANDARD, EXPRESS");
    String type = in.id("Delivery type filter");

    if (!type.equals("ALL")
        && !type.equals("STANDARD")
        && !type.equals("EXPRESS")) {
      System.out.println("Invalid delivery type. Search cancelled.");
      return;
    }

    var results = desk.search(query, status, type);

    System.out.println("\nMatching shipments: " + results.size());

    if (results.isEmpty()) {
      System.out.println("No matching shipments found.");
      return;
    }

    System.out.println("ID        From            To              Status            Type       INR");

    for (var p : results) {
      System.out.printf(
          "%-9s %-15.15s %-15.15s %-17s %-10s %s%n",
          p.id(),
          p.source(),
          p.destination(),
          p.current().status(),
          p.type(),
          p.fee());
    }
  }

  /** Display one shipment in the standard list format. */
  private void printShipment(Shipment p) {
    System.out.printf(
        "%-9s %-15.15s %-15.15s %-17s %s%n",
        p.id(),
        p.source(),
        p.destination(),
        p.current().status(),
        p.fee());
  }
}

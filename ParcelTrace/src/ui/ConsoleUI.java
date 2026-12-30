package ui;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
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
              + "6. Exit");
      int choice = in.number("Choice", 1, 6);
      if (choice == 6) {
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

  private void attempts(Shipment p) {
    if (p.attempts() > 0)
      System.out.println("Delivery attempts: " + p.attempts() + " of " + desk.maxAttempts());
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
        attempts(p);
        for (var e : p.history())
          System.out.printf("%-29s %-17s %-15s %s%n", e.time(), e.status(), e.location(), e.note());
      }
      case 3 -> {
        var p = desk.find(in.id("Tracking ID"));
        var choices = desk.nextStages(p);
        if (choices.isEmpty()) {
          System.out.println(
              (p.current().status() == Stage.RETURNED ? "Returned to sender." : "Delivered.")
                  + " Tracking closed.");
          return;
        }
        attempts(p);
        System.out.println("Current: " + p.current().status() + " | Allowed: " + choices);
        Stage next = Stage.valueOf(in.id("New status"));
        String place = in.text("Location"), note = in.read("Remarks (optional)");
        if (in.confirm("Record event"))
          System.out.println("Recorded " + desk.move(p.id(), next, place, note).current());
      }
      case 4 -> {
        System.out.println("ID        From            To              Status            INR");
        for (var p : desk.all())
          System.out.printf(
              "%-9s %-15.15s %-15.15s %-17s %s%n",
              p.id(), p.source(), p.destination(), p.current().status(), p.fee());
      }
      case 5 -> {
        var all = desk.all();
        System.out.println("Registered: " + all.size());
        for (Stage stage : Stage.values())
          System.out.printf(
              "%-18s %d%n", stage, all.stream().filter(p -> p.current().status() == stage).count());
        System.out.println(
            "Total INR "
                + all.stream().map(Shipment::fee).reduce(BigDecimal.ZERO, BigDecimal::add));
      }
    }
  }
}


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import models.Stage;
import services.Dispatch;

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
      var path = tmp.resolve("p.csv");
      var a = new Dispatch(path);

      var p =
          a.book(
              "SearchTestSender",
              "0000000000",
              "SearchTestReceiver",
              "0000000001",
              "SearchCityNorth",
              "SearchCitySouth",
              "2",
              "100",
              "STANDARD");

      check(p.id().equals("PT10016"), "new ID");
      check(p.fee().toString().equals("140.00"), "standard");
      check(a.price("2", "100", "EXPRESS").toString().equals("182.00"), "express");

      rejects(() -> a.price("-1", "1", "EXPRESS"), "negative weight");
      rejects(() -> a.move(p.id(), Stage.DELIVERED, "B", ""), "skip");

      check(
          a.move(p.id(), Stage.DISPATCHED, "A", "").history().size() == 2,
          "valid handoff");

      var b = new Dispatch(path);
      check(b.find(p.id()).history().size() == 2, "history restored");

      var second =
          b.book(
              "AnotherSearchSender",
              "0000000002",
              "AnotherSearchReceiver",
              "0000000003",
              "SearchCityNorth",
              "SearchCityEast",
              "3",
              "150",
              "EXPRESS");

      check(second.id().equals("PT10017"), "restart ID");

      // Search and filtering tests.
      check(
          b.search("searchtestsender", null, "ALL").size() == 1,
          "case-insensitive text search");

      check(
          b.search("AnotherSearchSender", null, "EXPRESS").size() == 1,
          "express delivery filter");

      check(
          b.search("SearchTestSender", null, "STANDARD").size() == 1,
          "standard delivery filter");

      check(
          b.search("SearchTestSender", Stage.DISPATCHED, "ALL").size() == 1,
          "status filter");

      check(
          b.search("SearchCityNorth", Stage.BOOKED, "EXPRESS").size() == 1,
          "combined search filters");

      check(
          b.search("NoSuchShipmentLocation", null, "ALL").isEmpty(),
          "no matching search results");

      rejects(
          () -> b.search("", null, "PRIORITY"),
          "invalid delivery type filter");

      // Delivery analytics test shipment.
      var analyticsShipment =
          b.book(
              "AnalyticsSender",
              "0000000004",
              "AnalyticsReceiver",
              "0000000005",
              "AnalyticsNorth",
              "AnalyticsSouth",
              "2",
              "100",
              "STANDARD");

      // Complete delivery flow with one failed attempt and retry.
      b.move(analyticsShipment.id(), Stage.DISPATCHED, "Hub A", "");
      b.move(analyticsShipment.id(), Stage.IN_TRANSIT, "Hub B", "");
      b.move(analyticsShipment.id(), Stage.OUT_FOR_DELIVERY, "City Hub", "");
      b.move(analyticsShipment.id(), Stage.DELIVERY_FAILED, "Destination", "Not available");
      b.move(analyticsShipment.id(), Stage.OUT_FOR_DELIVERY, "City Hub", "Retry");
      b.move(analyticsShipment.id(), Stage.DELIVERED, "Destination", "Delivered");

      // Delivery performance analytics tests.
      check(
          b.deliveredCount() == 3,
          "analytics delivered shipment count");

      check(
          b.activeCount() == 13,
          "analytics active shipment count");

      check(
          b.failedDeliveryCount() == 2,
          "analytics failed shipment count");

      check(
          b.totalDeliveryAttempts() == 8,
          "analytics total delivery attempts");

      check(
          b.totalFailedAttempts() == 3,
          "analytics total failed attempts");

      check(
          b.averageDeliveryTime().isPresent(),
          "analytics average delivery time");

      check(
          b.find(analyticsShipment.id()).current().status() == Stage.DELIVERED,
          "analytics successful retry completion");

      check(
          Stage.DELIVERY_FAILED.allows(Stage.OUT_FOR_DELIVERY)
              && !Stage.DELIVERED.allows(Stage.DISPATCHED),
          "retry and final state");

      Files.writeString(
          path,
          Files.readAllLines(path).getFirst() + "\n",
          StandardOpenOption.APPEND);

      rejects(() -> new Dispatch(path), "duplicate rejected");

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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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

  static void fail(Dispatch desk, String id) throws Exception {
    desk.move(id, Stage.OUT_FOR_DELIVERY, "B", "");
    desk.move(id, Stage.DELIVERY_FAILED, "B", "Nobody home");
  }

  static Path settings(Path folder, String name, String extra) throws IOException {
    var lines = Files.readAllLines(Path.of("data/rates.txt"));
    lines.removeIf(line -> line.startsWith("maxAttempts"));
    if (!extra.isEmpty()) lines.add(extra);
    return Files.write(folder.resolve(name), lines);
  }

  /** PT10006 is a sample parcel whose first delivery attempt has failed. */
  static void returns(Path tmp) throws Exception {
    var path = tmp.resolve("returns.csv");
    var desk = new Dispatch(path);
    String id = "PT10006";
    check(desk.find(id).attempts() == 1, "sample attempt counted");
    check(
        desk.nextStages(desk.find(id)).equals(List.of(Stage.OUT_FOR_DELIVERY, Stage.RETURNING)),
        "retry or return offered");
    rejects(() -> desk.move(id, Stage.RETURNED, "A", ""), "return cannot skip a step");
    fail(desk, id);
    fail(desk, id);
    check(desk.find(id).attempts() == 3, "three attempts");
    check(
        desk.nextStages(desk.find(id)).equals(List.of(Stage.RETURNING)),
        "only return offered at the limit");
    byte[] saved = Files.readAllBytes(path);
    rejects(() -> desk.move(id, Stage.OUT_FOR_DELIVERY, "B", ""), "fourth attempt refused");
    check(
        Arrays.equals(saved, Files.readAllBytes(path)) && desk.find(id).attempts() == 3,
        "refused attempt changes nothing");

    var strict = new Dispatch(path, settings(tmp, "one.txt", "maxAttempts=1"));
    check(strict.find(id).attempts() == 3, "journal over a lowered limit loads");
    var loose = new Dispatch(path, settings(tmp, "five.txt", "maxAttempts=5"));
    check(
        loose.nextStages(loose.find(id)).contains(Stage.OUT_FOR_DELIVERY),
        "raised limit allows another attempt");
    check(
        new Dispatch(path, settings(tmp, "none.txt", "")).maxAttempts() == 3, "default limit is 3");
    for (String bad : List.of("0", "-1", "100", "2.5", "two", ""))
      rejects(
          () -> new Dispatch(path, settings(tmp, "bad.txt", "maxAttempts=" + bad)),
          "limit refused: '" + bad + "'");

    desk.move(id, Stage.RETURNING, "B", "Limit reached");
    rejects(() -> desk.move(id, Stage.OUT_FOR_DELIVERY, "B", ""), "no delivery during a return");
    var restarted = new Dispatch(path);
    check(
        restarted.find(id).current().status() == Stage.RETURNING, "return restored after restart");
    restarted.move(id, Stage.RETURNED, "A", "");
    check(restarted.nextStages(restarted.find(id)).isEmpty(), "returned parcel is closed");
    rejects(() -> restarted.move(id, Stage.DISPATCHED, "A", ""), "closed parcel stays closed");
    check(
        restarted.nextStages(restarted.find("PT10003")).equals(List.of(Stage.OUT_FOR_DELIVERY)),
        "first attempt unaffected");
  }

  public static void main(String[] args) throws Exception {
    Path tmp = Files.createTempDirectory("checks");
    try {
      var path = tmp.resolve("p.csv");
      var a = new Dispatch(path);
      var p = a.book("Ira", "0000000000", "Ram", "0000000001", "A", "B", "2", "100", "STANDARD");
      check(p.id().equals("PT10016"), "new ID");
      check(p.fee().toString().equals("140.00"), "standard");
      check(a.price("2", "100", "EXPRESS").toString().equals("182.00"), "express");
      rejects(() -> a.price("-1", "1", "EXPRESS"), "negative weight");
      rejects(() -> a.move(p.id(), Stage.DELIVERED, "B", ""), "skip");
      check(a.move(p.id(), Stage.DISPATCHED, "A", "").history().size() == 2, "valid handoff");
      var b = new Dispatch(path);
      check(b.find(p.id()).history().size() == 2, "history restored");
      check(
          b.book("Ira", "0000000000", "Ram", "0000000001", "A", "B", "2", "100", "STANDARD")
              .id()
              .equals("PT10017"),
          "restart ID");
      check(
          Stage.DELIVERY_FAILED.allows(Stage.OUT_FOR_DELIVERY)
              && !Stage.DELIVERED.allows(Stage.DISPATCHED),
          "retry and final state");
      returns(tmp);
      Files.writeString(
          path, Files.readAllLines(path).getFirst() + "\n", StandardOpenOption.APPEND);
      rejects(() -> new Dispatch(path), "duplicate rejected");
      System.out.println("Passed " + passed);
    } finally {
      try (var paths = Files.walk(tmp)) {
        for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
      }
    }
  }
}

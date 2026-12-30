package models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Booking details and the append-only handoff sequence. */
public record Shipment(
    String id,
    String sender,
    String phone,
    String receiver,
    String mobile,
    String source,
    String destination,
    BigDecimal kg,
    BigDecimal km,
    String type,
    BigDecimal fee,
    List<Event> history) {
  public Shipment {
    history = List.copyOf(history);
  }

  public Event current() {
    return history.getLast();
  }

  /** Number of times the parcel left for the receiver, including an attempt in progress. */
  public int attempts() {
    return (int) history.stream().filter(e -> e.status() == Stage.OUT_FOR_DELIVERY).count();
  }

  public Shipment with(Event event) {
    var list = new ArrayList<>(history);
    list.add(event);
    return new Shipment(
        id, sender, phone, receiver, mobile, source, destination, kg, km, type, fee, list);
  }
}

package gamehub;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

public class Session {
    private final Customer customer;
    private GamingStation station;
    private final LocalDateTime start;
    private final boolean extraController;
    private int plannedMinutes;
    private final int[] orders;
    private LocalDateTime end;
    private double paid;

    Session(Customer customer, GamingStation station, LocalDateTime start,
            int plannedMinutes, boolean extraController) {
        if (plannedMinutes < 0 || plannedMinutes % 30 != 0) {
            throw new BookingException("Choose open play or a multiple of 30 minutes.");
        }
        if (extraController && !station.supportsController()) {
            throw new BookingException("A second controller is only available on consoles.");
        }
        this.customer = customer;
        this.station = station;
        this.start = start;
        this.plannedMinutes = plannedMinutes;
        this.extraController = extraController;
        this.orders = new int[Snack.values().length];
    }

    // Copy an open session before editing it. A failed save cannot change the original.
    Session(Session source) {
        this(source.customer, source.station, source.start, source.plannedMinutes, source.extraController);
        System.arraycopy(source.orders, 0, orders, 0, orders.length);
    }

    public Customer getCustomer() { return customer; }
    public GamingStation getStation() { return station; }
    public LocalDateTime getStart() { return start; }
    public LocalDateTime getEnd() { return end; }
    public boolean hasExtraController() { return extraController; }
    public int getPlannedMinutes() { return plannedMinutes; }
    public boolean isOpen() { return end == null; }
    public double getPaid() { return paid; }

    void moveTo(GamingStation next) {
        if (station.getClass() != next.getClass()) {
            throw new BookingException("Choose another station of the same type to keep the rate.");
        }
        station = next;
    }

    void extend() {
        if (plannedMinutes == 0) throw new BookingException("Open play has no time limit.");
        plannedMinutes += 30;
    }

    public int count(Snack snack) {
        return orders[snack.ordinal()];
    }

    void setCount(Snack snack, int count) {
        if (count < 0 || count > 99) throw new BookingException("Use 0 to 99 of each item.");
        orders[snack.ordinal()] = count;
    }

    public int getSnackTotal() {
        int sum = 0;
        for (Snack snack : Snack.values()) sum += snack.getPrice() * count(snack);
        return sum;
    }

    public int minutesAt(LocalDateTime time) {
        Duration elapsed = Duration.between(start, isOpen() ? time : end);
        if (elapsed.isNegative()) throw new BookingException("Check the clock. The session starts later.");
        long minutes = elapsed.toMinutes();
        if (elapsed.compareTo(Duration.ofMinutes(minutes)) > 0) minutes++;
        return Math.toIntExact(Math.max(1, minutes));
    }

    public String clock(LocalDateTime now) {
        long seconds = Math.max(0, Duration.between(start, isOpen() ? now : end).getSeconds());
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    public String timeLeft(LocalDateTime now) {
        if (plannedMinutes == 0) return "Open play";
        long left = plannedMinutes - Duration.between(start, now).toMinutes();
        return left > 0 ? left + " min left" : "Time up";
    }

    public Bill billAt(LocalDateTime time) {
        return new Bill(this, minutesAt(time));
    }

    void finish(LocalDateTime when, double amount) {
        if (when.isBefore(start) || !Double.isFinite(amount) || amount < 0) {
            throw new BookingException("Invalid checkout details.");
        }
        end = when;
        paid = amount;
    }
}

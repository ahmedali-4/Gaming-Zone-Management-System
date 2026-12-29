package gamehub;

// Abstraction: every station has an ID, a display name and a pricing rule.
public abstract class GamingStation {
    private final String id;
    private final String type;

    protected GamingStation(String id, String type) {
        this.id = id;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public boolean supportsController() {
        return false;
    }

    // Subclasses choose the rate. This method converts minutes into rupees.
    protected double chargeFor(int minutes, int hourlyRate) {
        if (minutes < 1) {
            throw new BookingException("Playing time must be at least one minute.");
        }
        return Bill.round(minutes * (double) hourlyRate / 60);
    }

    public abstract double calculateBill(int minutes);

    @Override
    public String toString() {
        return type + " " + id.substring(2);
    }
}

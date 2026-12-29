package gamehub;

// Encapsulation keeps the name and membership valid after registration.
public class Customer {
    private final String name;
    private final boolean vip;

    public Customer(String name, boolean vip) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 40
                || name.matches("(?s).*[|\\p{Cntrl}].*")) {
            throw new BookingException("Enter a name of 1 to 40 characters without | or control characters.");
        }
        this.name = name.trim();
        this.vip = vip;
    }

    public String getName() {
        return name;
    }

    public boolean isVip() {
        return vip;
    }

    public double getDiscountRate() {
        return vip ? 0.15 : 0;
    }
}

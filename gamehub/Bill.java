package gamehub;

import java.util.Locale;

public class Bill implements Payable {
    public static final int CONTROLLER_FEE = 50;
    private final int minutes;
    private final double gaming;
    private final int controller;
    private final int snacks;
    private final double discount;

    public Bill(Session session, int minutes) {
        this.minutes = minutes;
        // Polymorphism: Java calls the pricing method for the actual station type.
        gaming = session.getStation().calculateBill(minutes);
        controller = session.hasExtraController() ? CONTROLLER_FEE : 0;
        snacks = session.getSnackTotal();
        discount = round((gaming + controller + snacks) * session.getCustomer().getDiscountRate());
    }

    public static double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    public static String money(double amount) {
        return String.format(Locale.ROOT, "PKR %,.2f", amount);
    }

    @Override
    public double getAmountDue() {
        return round(gaming + controller + snacks - discount);
    }

    @Override
    public String toString() {
        String lines = "Play time (" + minutes + " min)     " + money(gaming);
        if (controller > 0) lines += "\nSecond controller     " + money(controller);
        if (snacks > 0) lines += "\nSnacks and drinks     " + money(snacks);
        if (discount > 0) lines += "\nVIP discount (15%)   -" + money(discount);
        return lines + "\n\nTOTAL     " + money(getAmountDue());
    }
}

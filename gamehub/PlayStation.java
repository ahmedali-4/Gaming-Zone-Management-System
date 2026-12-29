package gamehub;

public class PlayStation extends GamingStation {
    public PlayStation(int number) {
        super("PS" + number, "PlayStation");
    }

    @Override
    public double calculateBill(int minutes) {
        return chargeFor(minutes, 300);
    }

    @Override
    public boolean supportsController() {
        return true;
    }
}

package gamehub;

public class Xbox extends GamingStation {
    public Xbox(int number) {
        super("XB" + number, "Xbox");
    }

    @Override
    public double calculateBill(int minutes) {
        return chargeFor(minutes, 250);
    }

    @Override
    public boolean supportsController() {
        return true;
    }
}

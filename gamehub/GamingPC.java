package gamehub;

public class GamingPC extends GamingStation {
    public GamingPC(int number) {
        super("PC" + number, "Gaming PC");
    }

    @Override
    public double calculateBill(int minutes) {
        return chargeFor(minutes, 200);
    }
}

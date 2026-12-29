package gamehub;

public enum Snack {
    CHIPS("Chips", 80),
    SANDWICH("Sandwich", 250),
    COLA("Cola", 100),
    WATER("Water", 60);

    private final String name;
    private final int price;

    Snack(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name;
    }
}

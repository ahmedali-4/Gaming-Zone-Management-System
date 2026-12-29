package gamehub;

public class BookingException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}

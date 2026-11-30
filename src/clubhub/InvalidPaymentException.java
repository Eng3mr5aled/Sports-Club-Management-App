package clubhub;

/** [S4] Thrown when a payment is invalid (bad amount, already paid, ...). */
public class InvalidPaymentException extends ClubException {
    public InvalidPaymentException(String message) { super(message); }
}

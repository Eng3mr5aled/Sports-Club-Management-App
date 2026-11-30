package clubhub;

/** [S4] Anything that can be paid and produce a receipt. */
public interface Payable {
    double getAmount();
    boolean isPaid();
    void processPayment() throws InvalidPaymentException;
    String getReceipt();
}

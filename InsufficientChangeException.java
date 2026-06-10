package vendingmachine;

/**
 * Exception thrown when the Vending Machine cannot return the exact change.
 */
public class InsufficientChangeException extends Exception {
    public InsufficientChangeException(String message) {
        super(message);
    }
}

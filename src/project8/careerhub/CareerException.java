package project8;

/**
 * Thrown when an action breaks one of the system rules
 * (duplicate registration, event full, already applied, etc.).
 */
public class CareerException extends Exception {

    public CareerException(String message) {
        super(message);
    }
}

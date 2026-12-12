
package battleships;

public class FailedToPlaceShipException extends RuntimeException {

    public FailedToPlaceShipException(String message) {
        super(message);
    }
}

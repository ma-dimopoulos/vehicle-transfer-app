package gr.hua.dit.ds.vehicle_transfer_app.exception;

public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
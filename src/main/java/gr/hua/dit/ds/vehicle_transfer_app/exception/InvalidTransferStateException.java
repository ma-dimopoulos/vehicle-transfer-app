package gr.hua.dit.ds.vehicle_transfer_app.exception;

public class InvalidTransferStateException extends RuntimeException {
    public InvalidTransferStateException(String message) {
        super(message);
    }
}
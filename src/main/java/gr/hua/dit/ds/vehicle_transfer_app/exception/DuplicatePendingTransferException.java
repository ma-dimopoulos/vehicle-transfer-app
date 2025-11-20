package gr.hua.dit.ds.vehicle_transfer_app.exception;

public class DuplicatePendingTransferException extends RuntimeException {
    public DuplicatePendingTransferException(String message) {
        super(message);
    }
}
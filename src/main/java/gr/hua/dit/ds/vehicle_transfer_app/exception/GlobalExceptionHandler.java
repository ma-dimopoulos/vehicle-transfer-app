package gr.hua.dit.ds.vehicle_transfer_app.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    /** 
     * Not Found 
     */
    @ExceptionHandler({
        UserNotFoundException.class,
        VehicleNotFoundException.class,
        TransferNotFoundException.class
    })
    public String handleNotFoundExceptions(RuntimeException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "error/404";
    }


    /**
     * Unauthorized access (unexpected in UI flow)
     * (TransferController handles UnauthorizedActionException for UI buttons,
     * so these here are catch-all for other contexts.)
     */
    @ExceptionHandler(UnauthorizedActionException.class)
    public String handleUnauthorizedAction(RuntimeException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "error/generic-error";
    }


    /**
     * Fallback for UNEXPECTED EXCEPTIONS 
     * Anything else not explicitly handled → generic error.
     */
    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(Exception ex, Model model) {
        model.addAttribute("error", "Unexpected error: " + ex.getMessage());
        return "error/generic-error";
    }
}
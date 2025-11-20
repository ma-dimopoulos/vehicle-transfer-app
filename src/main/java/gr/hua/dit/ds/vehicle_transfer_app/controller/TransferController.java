package gr.hua.dit.ds.vehicle_transfer_app.controller;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Transfer;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.service.TransferService;
import gr.hua.dit.ds.vehicle_transfer_app.service.UserService;
import gr.hua.dit.ds.vehicle_transfer_app.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final VehicleService vehicleService;
    private final UserService userService;

    @GetMapping
    public String listTransfers(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String open,
            Model model) {

        User user = userService.findByUsername(userDetails.getUsername());

        List<Transfer> incomingPending = transferService.findIncomingPending(user);
        List<Transfer> outgoingPending = transferService.findOutgoingPending(user);
        List<Transfer> history = transferService.findUserHistory(user);

        model.addAttribute("incomingTransfers", incomingPending);
        model.addAttribute("outgoingTransfers", outgoingPending);
        model.addAttribute("history", history);
        model.addAttribute("vehicles", vehicleService.findByActiveOwner(user));

        if ("1".equals(open)) {
            model.addAttribute("openCreateModal", true);
        }

        return "transfers/list";
    }


    @PostMapping("/create")
    public String createTransfer(@RequestParam(required = false) Long vehicleId,
                                 @RequestParam(required = false) String receiverVat,
                                 @RequestParam(required = false) String region,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        User fromUser = userService.findByUsername(userDetails.getUsername());

        boolean hasErrors = false;

        if (receiverVat == null || receiverVat.isBlank()) {
            model.addAttribute("error_vat", "VAT is required.");
            hasErrors = true;
        }
        if (region == null || region.isBlank()) {
            model.addAttribute("error_region", "Region is required.");
            hasErrors = true;
        }
        if (vehicleId == null) {
            model.addAttribute("error_vehicle", "Please select a vehicle.");
            hasErrors = true;
        }

        if (hasErrors) {
            reloadPageData(model, fromUser);
            model.addAttribute("openCreateModal", true);
            model.addAttribute("preselectedVehicleId", vehicleId);
            return "transfers/list";
        }

        try {
            transferService.createTransfer(vehicleId, fromUser.getId(), receiverVat, region);
        } catch (RuntimeException e) {
            reloadPageData(model, fromUser);
            model.addAttribute("openCreateModal", true);
            model.addAttribute("preselectedVehicleId", vehicleId);

            String msg = e.getMessage();

            if (msg.contains("Receiver not found")) {
                model.addAttribute("error_vat", msg);
            } else if (msg.contains("Cannot transfer vehicle without a valid MOT")) {
                model.addAttribute("error_vehicle", msg);
            } else {
                model.addAttribute("error_general", msg);
            }

            return "transfers/list";
        }

        return "redirect:/transfers";
    }

    @PostMapping("/{id}/accept")
    public String acceptTransfer(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {

        User currentUser = userService.findByUsername(userDetails.getUsername());

        try {
            transferService.acceptTransfer(id, currentUser.getId());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/vehicles";
    }

    @PostMapping("/{id}/reject")
    public String rejectTransfer(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {

        User currentUser = userService.findByUsername(userDetails.getUsername());

        try {
            transferService.rejectTransfer(id, currentUser.getId());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/transfers";
    }

    @PostMapping("/{id}/cancel")
    public String cancelTransfer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User currentUser = userService.findByUsername(userDetails.getUsername());

        try {
            transferService.cancelTransfer(id, currentUser.getId());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/transfers";
    }

    private void reloadPageData(Model model, User user) {
        model.addAttribute("incomingTransfers", transferService.findIncomingPending(user));
        model.addAttribute("outgoingTransfers", transferService.findOutgoingPending(user));
        model.addAttribute("history", transferService.findUserHistory(user));
        model.addAttribute("vehicles", vehicleService.findByActiveOwner(user));
    }
}
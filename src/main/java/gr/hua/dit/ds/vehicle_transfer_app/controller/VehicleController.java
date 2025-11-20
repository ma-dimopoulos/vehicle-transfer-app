package gr.hua.dit.ds.vehicle_transfer_app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicatePlateNumberException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.InvalidTransferStateException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.UnauthorizedActionException;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.service.UserService;
import gr.hua.dit.ds.vehicle_transfer_app.service.VehicleService;

@Controller
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final UserService userService;

    @GetMapping
    public String listUserVehicles(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("vehicles", vehicleService.findByActiveOwner(user));
        if (!model.containsAttribute("vehicleForm")) {
            model.addAttribute("vehicleForm", new Vehicle());
        }        
        model.addAttribute("wideLayout", true); 
        return "vehicles/list";
    }

    @PostMapping
    public String addVehicle(
            @Valid @ModelAttribute("vehicleForm") Vehicle vehicle,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes,
            Model model) {

        User user = userService.findByUsername(userDetails.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("vehicles", vehicleService.findByActiveOwner(user));
            model.addAttribute("openAddModal", true);
            return "vehicles/list";
        }
        vehicle.setOwner(user);
        try {
            vehicleService.addVehicle(vehicle);
        } catch (DuplicatePlateNumberException e) {
            result.rejectValue("plateNumber", null, e.getMessage());
            model.addAttribute("vehicles", vehicleService.findByActiveOwner(user));
            
            model.addAttribute("openAddModal", true);
            return "vehicles/list";
        }
        
        return "redirect:/vehicles";
    }

    @PostMapping("/edit/{id}")
    public String editVehicle(
            @PathVariable Long id,
            @RequestParam String color,
            @RequestParam boolean mot,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(userDetails.getUsername());
   
        try {
            vehicleService.updateVehicle(id, color, mot, user);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/vehicles";
    }


    @PostMapping("/delete/{id}")
    public String deleteVehicle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(userDetails.getUsername());

        try {
            vehicleService.deleteVehicle(id, user);
        } catch (InvalidTransferStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (UnauthorizedActionException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/vehicles";
    }
}
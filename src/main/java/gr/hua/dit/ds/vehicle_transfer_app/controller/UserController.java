package gr.hua.dit.ds.vehicle_transfer_app.controller;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Role;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateEmailException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateUsernameException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateVatException;
import gr.hua.dit.ds.vehicle_transfer_app.repository.RoleRepository;
import gr.hua.dit.ds.vehicle_transfer_app.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class UserController {
    
    private final UserService userService; 
    private final RoleRepository roleRepository; 
    private final PasswordEncoder passwordEncoder; 

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "error", required = false) String error, Model model) {
        model.addAttribute("activePage", "login");
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password. Please try again.");
        }
        return "auth/login"; // templates/auth/login.html
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("activePage", "register");
        model.addAttribute("user", new User());
        return "auth/register"; // templates/auth/register.html
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                            BindingResult result,
                            @RequestParam("confirmPassword") String confirmPassword,
                            Model model,
                            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        if (!user.getPassword().equals(confirmPassword)) {
            result.rejectValue("password", "error.user", "Passwords do not match.");
            return "auth/register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Role role = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default role not found!"));
        user.setRoles(Set.of(role));

        try {
            userService.createUser(user);
        } catch (DuplicateUsernameException e) {
            result.rejectValue("username", null, e.getMessage());
            return "auth/register";
        } catch (DuplicateVatException e) {
            result.rejectValue("vat", null, e.getMessage());
            return "auth/register";
        } catch (DuplicateEmailException e) {
            result.rejectValue("email", null, e.getMessage());
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Your account has been created successfully! Please sign in.");
        return "redirect:/auth/login";
    }
}
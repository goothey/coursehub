package com.coursehub.controller;

import com.coursehub.model.AppUser;
import com.coursehub.model.RegistrationForm;
import com.coursehub.model.Role;
import com.coursehub.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegistrationForm form,
                           BindingResult bindingResult) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (form.getUsername() != null && userRepository.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "taken", "That username is already taken");
        }
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        // New sign-ups are always Students. Only an admin can change roles.
        AppUser user = new AppUser(
                form.getUsername(),
                form.getEmail(),
                passwordEncoder.encode(form.getPassword()),
                Role.STUDENT);
        // Instructor access is only a request until an admin approves it
        user.setInstructorRequested(form.isRequestInstructor());
        userRepository.save(user);
        return "redirect:/login?registered";
    }
}

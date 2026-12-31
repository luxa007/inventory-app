package com.Luxa.inventory.controller;

import com.Luxa.inventory.exception.ResourceNotFoundException;
import com.Luxa.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final UserService userService;

    private final boolean registrationEnabled;

    public RegisterController(UserService userService,
                              @Value("${app.registration.enabled:false}") boolean registrationEnabled) {
        this.userService = userService;
        this.registrationEnabled = registrationEnabled;
    }

    private void requireRegistrationEnabled() {
        if (!registrationEnabled) {
            throw new ResourceNotFoundException("Registration is closed.");
        }
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        requireRegistrationEnabled();
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password) {
        requireRegistrationEnabled();
        userService.registerViewer(username, password);
        return "redirect:/login";
    }
}

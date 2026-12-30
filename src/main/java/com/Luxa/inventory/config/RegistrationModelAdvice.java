package com.Luxa.inventory.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Lets templates hide registration links when registration is off. */
@ControllerAdvice
public class RegistrationModelAdvice {

    @Value("${app.registration.enabled:false}")
    private boolean registrationEnabled;

    @ModelAttribute("registrationEnabled")
    public boolean registrationEnabled() {
        return registrationEnabled;
    }
}

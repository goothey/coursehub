package com.coursehub.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

// Makes the logged-in user and their role available to every page (used by the navbar)
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute
    public void addCurrentUser(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }
        boolean isAdmin = hasAuthority(authentication, "ROLE_ADMIN");
        boolean isInstructor = hasAuthority(authentication, "ROLE_INSTRUCTOR");

        model.addAttribute("currentUser", authentication.getName());
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("canAddCourses", isAdmin || isInstructor);
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority));
    }
}

package in.capgemini.auth_service.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import in.capgemini.auth_service.entities.User;
import in.capgemini.auth_service.service.AuthService;
import in.capgemini.auth_service.service.LoginRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    // ✅ REGISTER
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.register(user);
    }

    // ✅ LOGIN (FIXED)
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {
        String token = service.login(request);
        return Map.of("token", token);
    }

    // ✅ RBAC APIs
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String admin() {
        return "Admin Access";
    }

    @PreAuthorize("hasRole('FOUNDER')")
    @GetMapping("/founder")
    public String founder() {
        return "Founder Access";
    }

    @PreAuthorize("hasRole('INVESTOR')")
    @GetMapping("/investor")
    public String investor() {
        return "Investor Access";
    }

    @PreAuthorize("hasRole('CO_FOUNDER')")
    @GetMapping("/cofounder")
    public String coFounder() {
        return "Co-Founder Access";
    }

    @GetMapping("/me")
    public Map<String, String> me(org.springframework.security.core.Authentication authentication) {
        return Map.of("email", authentication.getName());
    }
}

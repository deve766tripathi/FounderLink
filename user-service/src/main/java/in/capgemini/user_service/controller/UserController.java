package in.capgemini.user_service.controller;

import in.capgemini.user_service.dto.UserRequestDTO;
import in.capgemini.user_service.entity.UserProfile;
import in.capgemini.user_service.response.ApiResponse;
import in.capgemini.user_service.service.UserService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService service;

    // 🔐 Only ADMIN can create users
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserProfile> create(@Valid @RequestBody UserRequestDTO dto) {
        return new ApiResponse<>(true, "User created", service.create(dto));
    }

    // 🔐 Any authenticated user
    @GetMapping("/{id}")
    public ApiResponse<UserProfile> get(@PathVariable Long id) {
        return new ApiResponse<>(true, "User fetched", service.getById(id));
    }

    // 🔐 Only ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserProfile>> getAll() {
        return new ApiResponse<>(true, "All users", service.getAll());
    }
}
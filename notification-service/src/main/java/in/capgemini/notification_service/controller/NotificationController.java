package in.capgemini.notification_service.controller;

import in.capgemini.notification_service.dto.NotificationRequestDTO;
import in.capgemini.notification_service.entity.Notification;
import in.capgemini.notification_service.response.ApiResponse;
import in.capgemini.notification_service.service.NotificationService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService service;

    @PostMapping
    public ApiResponse<Notification> send(@Valid @RequestBody NotificationRequestDTO dto) {

        return new ApiResponse<>(true, "Notification sent",
                service.send(dto));
    }

    @GetMapping("/me")
    public ApiResponse<List<Notification>> myNotifications(Authentication auth) {

        return new ApiResponse<>(true, "Fetched",
                service.getUserNotifications(auth.getName()));
    }
}
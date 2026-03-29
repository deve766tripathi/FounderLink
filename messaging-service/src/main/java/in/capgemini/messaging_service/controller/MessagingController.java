package in.capgemini.messaging_service.controller;

import in.capgemini.messaging_service.dto.MessageRequestDTO;
import in.capgemini.messaging_service.entity.Message;
import in.capgemini.messaging_service.response.ApiResponse;
import in.capgemini.messaging_service.service.MessageService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessagingController {

    @Autowired
    private MessageService service;

    @PostMapping
    public ApiResponse<Message> send(@Valid @RequestBody MessageRequestDTO dto,
                                    Authentication auth) {

        return new ApiResponse<>(true, "Message sent",
                service.send(dto, auth));
    }

    @GetMapping("/conversation/{email}")
    public ApiResponse<List<Message>> conversation(@PathVariable String email,
                                                   Authentication auth) {

        return new ApiResponse<>(true, "Conversation fetched",
                service.getConversation(email, auth));
    }
}
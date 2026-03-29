package in.capgemini.messaging_service.service;

import in.capgemini.messaging_service.dto.MessageRequestDTO;
import in.capgemini.messaging_service.entity.Message;

import org.springframework.security.core.Authentication;

import java.util.List;

public interface MessageService {

    Message send(MessageRequestDTO dto, Authentication auth);

    List<Message> getConversation(String otherUser, Authentication auth);
}
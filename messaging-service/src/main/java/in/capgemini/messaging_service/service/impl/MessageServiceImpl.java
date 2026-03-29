package in.capgemini.messaging_service.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import in.capgemini.messaging_service.dto.MessageRequestDTO;
import in.capgemini.messaging_service.entity.Message;
import in.capgemini.messaging_service.exception.ResourceNotFoundException;
import in.capgemini.messaging_service.messaging.MessageEvent;
import in.capgemini.messaging_service.messaging.MessageEventPublisher;
import in.capgemini.messaging_service.repository.MessageRepository;
import in.capgemini.messaging_service.service.MessageService;

@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);

    @Autowired
    private MessageRepository repo;

    @Autowired
    private MessageEventPublisher messageEventPublisher;

    @Override
    @CacheEvict(value = "conversations", key = "T(java.util.List).of(authentication.name, #dto.receiverEmail)")
    public Message send(MessageRequestDTO dto, Authentication auth) {
        logger.info("Message sent from {} to {}", auth.getName(), dto.getReceiverEmail());

        Message msg = new Message();
        msg.setSenderEmail(auth.getName());
        msg.setReceiverEmail(dto.getReceiverEmail());
        msg.setContent(dto.getContent());
        msg.setCreatedAt(LocalDateTime.now());

        Message saved = repo.save(msg);
        messageEventPublisher.publish(buildEvent(
                "MESSAGE_SENT",
                auth.getName(),
                saved.getId(),
                Map.of(
                        "senderEmail", saved.getSenderEmail(),
                        "receiverEmail", saved.getReceiverEmail(),
                        "createdAt", saved.getCreatedAt().toString())));

        return saved;
    }

    @Override
    @Cacheable(value = "conversations", key = "T(java.util.List).of(authentication.name, #otherUser)")
    public List<Message> getConversation(String otherUser, Authentication auth) {
        logger.info("Fetching conversation between {} and {}", auth.getName(), otherUser);

        List<Message> messages = repo.findBySenderEmailAndReceiverEmail(auth.getName(), otherUser);

        if (messages.isEmpty()) {
            throw new ResourceNotFoundException("No messages found");
        }

        return messages;
    }

    private MessageEvent buildEvent(
            String eventType,
            String performedBy,
            Long messageId,
            Map<String, Object> payload) {
        return new MessageEvent(eventType, performedBy, messageId, Instant.now(), payload);
    }
}

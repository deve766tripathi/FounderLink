package in.capgemini.messaging_service.repository;

import in.capgemini.messaging_service.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySenderEmailAndReceiverEmail(String sender, String receiver);

    List<Message> findByReceiverEmail(String receiver);
}
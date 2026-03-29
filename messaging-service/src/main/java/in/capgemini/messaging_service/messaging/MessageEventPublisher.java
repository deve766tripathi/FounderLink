package in.capgemini.messaging_service.messaging;

public interface MessageEventPublisher {

    void publish(MessageEvent event);
}

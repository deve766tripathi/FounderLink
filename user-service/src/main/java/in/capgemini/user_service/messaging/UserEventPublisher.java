package in.capgemini.user_service.messaging;

public interface UserEventPublisher {

    void publish(UserEvent event);
}

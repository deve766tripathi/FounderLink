package in.capgemini.auth_service.messaging;

public interface AuthEventPublisher {

    void publish(AuthEvent event);
}

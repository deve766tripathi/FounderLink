package in.capgemini.notification_service.messaging;

public interface NotificationEventPublisher {

    void publish(NotificationEvent event);
}

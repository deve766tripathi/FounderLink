package in.capgemini.startup_service.messaging;

public interface StartupEventPublisher {

    void publish(StartupEvent event);
}

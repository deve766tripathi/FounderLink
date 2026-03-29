package in.capgemini.team_service.messaging;

public interface TeamEventPublisher {

    void publish(TeamEvent event);
}

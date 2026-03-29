package in.capgemini.investment_service.messaging;

public interface InvestmentEventPublisher {

    void publish(InvestmentEvent event);
}

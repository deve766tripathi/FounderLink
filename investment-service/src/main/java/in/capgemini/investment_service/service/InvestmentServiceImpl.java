package in.capgemini.investment_service.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import in.capgemini.investment_service.dto.InvestmentRequestDTO;
import in.capgemini.investment_service.entity.Investment;
import in.capgemini.investment_service.exception.ResourceNotFoundException;
import in.capgemini.investment_service.messaging.InvestmentEvent;
import in.capgemini.investment_service.messaging.InvestmentEventPublisher;
import in.capgemini.investment_service.repository.InvestmentRepository;

@Service
public class InvestmentServiceImpl implements InvestmentService {

    private static final Logger logger = LoggerFactory.getLogger(InvestmentServiceImpl.class);

    @Autowired
    private InvestmentRepository repo;

    @Autowired
    private InvestmentEventPublisher investmentEventPublisher;

    @Override
    @CacheEvict(value = {"investments", "investor-investments", "startup-investments"}, allEntries = true)
    public Investment createInvestment(InvestmentRequestDTO dto, Authentication auth) {
        logger.info("Investment request by {}", auth.getName());

        Investment inv = new Investment();
        inv.setStartupId(dto.getStartupId());
        inv.setAmount(dto.getAmount());
        inv.setInvestorEmail(auth.getName());
        inv.setStatus("PENDING");

        Investment saved = repo.save(inv);

        logger.info("Investment created with id {}", saved.getId());
        investmentEventPublisher.publish(buildEvent("INVESTMENT_CREATED", saved));

        return saved;
    }

    @Override
    @Cacheable(value = "startup-investments", key = "#startupId")
    public List<Investment> getByStartup(Long startupId) {
        logger.info("Fetching investments for startup {}", startupId);

        List<Investment> list = repo.findByStartupId(startupId);

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No investments found for startup");
        }

        return list;
    }

    @Override
    @Cacheable(value = "investor-investments", key = "#auth.name")
    public List<Investment> getByInvestor(Authentication auth) {
        logger.info("Fetching investments for investor {}", auth.getName());

        return repo.findByInvestorEmail(auth.getName());
    }

    private InvestmentEvent buildEvent(String eventType, Investment investment) {
        return new InvestmentEvent(
            eventType,
            investment.getInvestorEmail(),
            investment.getId(),
            Instant.now(),
            Map.of(
                "startupId", investment.getStartupId(),
                "amount", investment.getAmount(),
                "status", investment.getStatus()
            )
        );
    }
}

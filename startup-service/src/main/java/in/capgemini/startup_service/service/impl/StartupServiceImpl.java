package in.capgemini.startup_service.service.impl;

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

import in.capgemini.startup_service.client.UserClient;
import in.capgemini.startup_service.dto.CoFounderRequestDTO;
import in.capgemini.startup_service.dto.InvestmentRequestDTO;
import in.capgemini.startup_service.dto.StartupRequestDTO;
import in.capgemini.startup_service.entities.CoFounder;
import in.capgemini.startup_service.entities.Investment;
import in.capgemini.startup_service.entities.Startup;
import in.capgemini.startup_service.exception.DuplicateResourceException;
import in.capgemini.startup_service.exception.ResourceNotFoundException;
import in.capgemini.startup_service.messaging.StartupEvent;
import in.capgemini.startup_service.messaging.StartupEventPublisher;
import in.capgemini.startup_service.repository.CoFounderRepository;
import in.capgemini.startup_service.repository.InvestmentRepository;
import in.capgemini.startup_service.repository.StartupRepository;
import in.capgemini.startup_service.service.StartupService;

@Service
public class StartupServiceImpl implements StartupService {

    private static final Logger logger = LoggerFactory.getLogger(StartupServiceImpl.class);

    @Autowired
    private StartupRepository startupRepository;

    @Autowired
    private InvestmentRepository investmentRepository;

    @Autowired
    private CoFounderRepository coFounderRepository;

    @Autowired
    private UserClient userClient;

    @Autowired
    private StartupEventPublisher startupEventPublisher;

    @Override
    @CacheEvict(value = "startups", allEntries = true)
    public Startup createStartup(StartupRequestDTO dto, Authentication auth) {
        logger.info("Creating startup for user: {}", auth.getName());

        Startup startup = new Startup();
        startup.setName(dto.getName());
        startup.setDescription(dto.getDescription());
        startup.setDomain(dto.getDomain());
        startup.setFundingGoal(dto.getFundingGoal());
        startup.setCreatedBy(auth.getName());

        Startup saved = startupRepository.save(startup);

        logger.info("Startup created successfully: {}", saved.getName());
        startupEventPublisher.publish(buildEvent(
            "STARTUP_CREATED",
            auth.getName(),
            saved.getId(),
            Map.of(
                "name", saved.getName(),
                "domain", saved.getDomain(),
                "fundingGoal", saved.getFundingGoal()
            )
        ));

        return saved;
    }

    @Override
    @CacheEvict(value = "startups", allEntries = true)
    public Investment invest(Long startupId, InvestmentRequestDTO dto, Authentication auth) {
        logger.info("Investment request by {} for startup {}", auth.getName(), startupId);

        startupRepository.findById(startupId)
            .orElseThrow(() -> {
                logger.error("Startup not found: {}", startupId);
                return new ResourceNotFoundException("Startup not found");
            });

        logger.info("Calling User Service for validation");
        String userResponse = userClient.getUser(1L);
        logger.info("User Service response: {}", userResponse);

        Investment investment = new Investment();
        investment.setStartupId(startupId);
        investment.setAmount(dto.getAmount());
        investment.setInvestorEmail(auth.getName());

        Investment saved = investmentRepository.save(investment);

        logger.info("Investment successful by {}", auth.getName());
        startupEventPublisher.publish(buildEvent(
            "STARTUP_INVESTMENT_CREATED",
            auth.getName(),
            startupId,
            Map.of(
                "amount", saved.getAmount(),
                "investorEmail", saved.getInvestorEmail()
            )
        ));

        return saved;
    }

    @Override
    @CacheEvict(value = "startups", allEntries = true)
    public CoFounder join(Long startupId, CoFounderRequestDTO dto, Authentication auth) {
        logger.info("User {} attempting to join startup {}", auth.getName(), startupId);

        startupRepository.findById(startupId)
            .orElseThrow(() -> {
                logger.error("Startup not found: {}", startupId);
                return new ResourceNotFoundException("Startup not found");
            });

        if (coFounderRepository.existsByStartupIdAndCoFounderEmail(startupId, auth.getName())) {
            logger.warn("User already joined startup: {}", auth.getName());
            throw new DuplicateResourceException("Already joined this startup");
        }

        CoFounder coFounder = new CoFounder();
        coFounder.setStartupId(startupId);
        coFounder.setRole(dto.getRole());
        coFounder.setCoFounderEmail(auth.getName());

        CoFounder saved = coFounderRepository.save(coFounder);

        logger.info("User {} joined startup {}", auth.getName(), startupId);
        startupEventPublisher.publish(buildEvent(
            "CO_FOUNDER_JOINED",
            auth.getName(),
            startupId,
            Map.of(
                "role", saved.getRole(),
                "coFounderEmail", saved.getCoFounderEmail()
            )
        ));

        return saved;
    }

    @Override
    @Cacheable("startups")
    public List<Startup> getAllStartups() {
        logger.info("Fetching all startups");
        return startupRepository.findAll();
    }

    private StartupEvent buildEvent(
            String eventType,
            String performedBy,
            Long startupId,
            Map<String, Object> payload) {
        return new StartupEvent(eventType, performedBy, startupId, Instant.now(), payload);
    }
}

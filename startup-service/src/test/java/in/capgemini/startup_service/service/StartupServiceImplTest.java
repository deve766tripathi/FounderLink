package in.capgemini.startup_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import in.capgemini.startup_service.client.UserClient;
import in.capgemini.startup_service.dto.CoFounderRequestDTO;
import in.capgemini.startup_service.dto.StartupRequestDTO;
import in.capgemini.startup_service.entities.CoFounder;
import in.capgemini.startup_service.entities.Startup;
import in.capgemini.startup_service.exception.DuplicateResourceException;
import in.capgemini.startup_service.messaging.StartupEventPublisher;
import in.capgemini.startup_service.repository.CoFounderRepository;
import in.capgemini.startup_service.repository.InvestmentRepository;
import in.capgemini.startup_service.repository.StartupRepository;
import in.capgemini.startup_service.service.impl.StartupServiceImpl;

@ExtendWith(MockitoExtension.class)
class StartupServiceImplTest {

    @Mock
    private StartupRepository startupRepository;

    @Mock
    private InvestmentRepository investmentRepository;

    @Mock
    private CoFounderRepository coFounderRepository;

    @Mock
    private UserClient userClient;

    @Mock
    private StartupEventPublisher startupEventPublisher;

    @InjectMocks
    private StartupServiceImpl startupService;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken("founder@example.com", null, List.of());
    }

    @Test
    void createStartupPersistsAndPublishesEvent() {
        StartupRequestDTO request = new StartupRequestDTO();
        request.setName("Alpha");
        request.setDescription("A sample startup description");
        request.setDomain("Fintech");
        request.setFundingGoal(10000);

        Startup saved = new Startup();
        saved.setId(1L);
        saved.setName("Alpha");
        saved.setDomain("Fintech");
        saved.setFundingGoal(10000);

        when(startupRepository.save(any(Startup.class))).thenReturn(saved);

        Startup result = startupService.createStartup(request, authentication);

        assertThat(result.getId()).isEqualTo(1L);
        verify(startupRepository).save(any(Startup.class));
        verify(startupEventPublisher).publish(any());
    }

    @Test
    void joinRejectsDuplicateCoFounder() {
        CoFounderRequestDTO request = new CoFounderRequestDTO();
        request.setRole("CTO");

        Startup startup = new Startup();
        startup.setId(1L);

        when(startupRepository.findById(1L)).thenReturn(Optional.of(startup));
        when(coFounderRepository.existsByStartupIdAndCoFounderEmail(1L, "founder@example.com")).thenReturn(true);

        assertThatThrownBy(() -> startupService.join(1L, request, authentication))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessage("Already joined this startup");
    }

    @Test
    void getAllStartupsReturnsRepositoryData() {
        Startup startup = new Startup();
        startup.setId(1L);
        startup.setName("Alpha");

        when(startupRepository.findAll()).thenReturn(List.of(startup));

        List<Startup> result = startupService.getAllStartups();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alpha");
    }
}

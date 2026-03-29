package in.capgemini.investment_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import in.capgemini.investment_service.dto.InvestmentRequestDTO;
import in.capgemini.investment_service.entity.Investment;
import in.capgemini.investment_service.exception.ResourceNotFoundException;
import in.capgemini.investment_service.messaging.InvestmentEventPublisher;
import in.capgemini.investment_service.repository.InvestmentRepository;

@ExtendWith(MockitoExtension.class)
class InvestmentServiceImplTest {

    @Mock
    private InvestmentRepository investmentRepository;

    @Mock
    private InvestmentEventPublisher investmentEventPublisher;

    @InjectMocks
    private InvestmentServiceImpl investmentService;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken("investor@example.com", null, List.of());
    }

    @Test
    void createInvestmentPersistsAndPublishesEvent() {
        InvestmentRequestDTO request = new InvestmentRequestDTO();
        request.setStartupId(1L);
        request.setAmount(5000);

        Investment saved = new Investment();
        saved.setId(1L);
        saved.setStartupId(1L);
        saved.setAmount(5000);
        saved.setInvestorEmail("investor@example.com");
        saved.setStatus("PENDING");

        when(investmentRepository.save(any(Investment.class))).thenReturn(saved);

        Investment result = investmentService.createInvestment(request, authentication);

        assertThat(result.getId()).isEqualTo(1L);
        verify(investmentRepository).save(any(Investment.class));
        verify(investmentEventPublisher).publish(any());
    }

    @Test
    void getByStartupThrowsWhenNoInvestmentsExist() {
        when(investmentRepository.findByStartupId(99L)).thenReturn(List.of());

        assertThatThrownBy(() -> investmentService.getByStartup(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("No investments found for startup");
    }

    @Test
    void getByInvestorReturnsRepositoryData() {
        Investment investment = new Investment();
        investment.setId(1L);
        investment.setInvestorEmail("investor@example.com");

        when(investmentRepository.findByInvestorEmail("investor@example.com")).thenReturn(List.of(investment));

        List<Investment> result = investmentService.getByInvestor(authentication);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getInvestorEmail()).isEqualTo("investor@example.com");
    }
}

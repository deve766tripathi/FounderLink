package in.capgemini.investment_service.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import in.capgemini.investment_service.entity.Investment;
import in.capgemini.investment_service.repository.InvestmentRepository;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.cloud.config.enabled=false",
    "eureka.client.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:investmentcontrollerdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "founderlink.messaging.enabled=false"
})
class InvestmentControllerSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private InvestmentRepository investmentRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();

        investmentRepository.deleteAll();
    }

    @Test
    void createRequiresAuthenticationHeaders() throws Exception {
        mockMvc.perform(post("/investments")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "startupId": 1,
                      "amount": 5000
                    }
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void investorCanCreateInvestment() throws Exception {
        mockMvc.perform(post("/investments")
                .header("X-User-Email", "investor@example.com")
                .header("X-User-Role", "INVESTOR")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "startupId": 1,
                      "amount": 5000
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void authenticatedUserCanFetchByStartup() throws Exception {
        Investment investment = new Investment();
        investment.setStartupId(7L);
        investment.setInvestorEmail("investor@example.com");
        investment.setAmount(2500);
        investment.setStatus("PENDING");
        investmentRepository.save(investment);

        mockMvc.perform(get("/investments/startup/7")
                .header("X-User-Email", "user@example.com")
                .header("X-User-Role", "USER"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].startupId").value(7));
    }

    @Test
    void authenticatedInvestorCanFetchOwnInvestments() throws Exception {
        Investment investment = new Investment();
        investment.setStartupId(3L);
        investment.setInvestorEmail("investor@example.com");
        investment.setAmount(9000);
        investment.setStatus("PENDING");
        investmentRepository.save(investment);

        mockMvc.perform(get("/investments/me")
                .header("X-User-Email", "investor@example.com")
                .header("X-User-Role", "INVESTOR"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].investorEmail").value("investor@example.com"));
    }
}

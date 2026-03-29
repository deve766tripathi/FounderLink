package in.capgemini.startup_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import in.capgemini.startup_service.entities.Startup;
import in.capgemini.startup_service.security.SecurityConfig;
import in.capgemini.startup_service.service.StartupService;

@WebMvcTest(controllers = StartupController.class)
@Import(SecurityConfig.class)
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.cloud.config.enabled=false",
    "eureka.client.enabled=false"
})
class StartupControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StartupService startupService;

    @Test
    void getAllIsPublic() throws Exception {
        Startup startup = new Startup();
        startup.setId(1L);
        startup.setName("Alpha");

        when(startupService.getAllStartups()).thenReturn(List.of(startup));

        mockMvc.perform(get("/startup/all"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data[0].name").value("Alpha"));
    }

    @Test
    void createRequiresAuthenticationHeaders() throws Exception {
        mockMvc.perform(post("/startup/create")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "Alpha",
                      "description": "A sample startup description",
                      "domain": "Fintech",
                      "fundingGoal": 10000
                    }
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void founderCanCreateStartup() throws Exception {
        Startup startup = new Startup();
        startup.setId(10L);
        startup.setName("Alpha");

        when(startupService.createStartup(any(), any(Authentication.class))).thenReturn(startup);

        mockMvc.perform(post("/startup/create")
                .header("X-User-Email", "founder@example.com")
                .header("X-User-Role", "FOUNDER")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "Alpha",
                      "description": "A sample startup description",
                      "domain": "Fintech",
                      "fundingGoal": 10000
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").value("Alpha"));

        verify(startupService).createStartup(any(), any(Authentication.class));
    }

    @Test
    void wrongRoleCannotCreateInvestment() throws Exception {
        mockMvc.perform(post("/startup/invest/1")
                .header("X-User-Email", "founder@example.com")
                .header("X-User-Role", "FOUNDER")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "amount": 5000
                    }
                    """))
            .andExpect(status().isForbidden());
    }
}

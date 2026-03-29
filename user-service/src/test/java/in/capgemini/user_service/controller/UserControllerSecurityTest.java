package in.capgemini.user_service.controller;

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

import in.capgemini.user_service.entity.UserProfile;
import in.capgemini.user_service.repository.UserRepository;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.cloud.config.enabled=false",
    "eureka.client.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:usercontrollerdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "founderlink.messaging.enabled=false"
})
class UserControllerSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();

        userRepository.deleteAll();
    }

    @Test
    void getByIdRequiresAuthenticationHeaders() throws Exception {
        mockMvc.perform(get("/users/1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserCanFetchOwnUserDetails() throws Exception {
        UserProfile profile = new UserProfile();
        profile.setName("Devesh");
        profile.setEmail("devesh@example.com");
        profile.setSkills("Java");
        profile.setExperience("5 years");
        profile.setBio("Builder");
        UserProfile saved = userRepository.save(profile);

        mockMvc.perform(get("/users/{id}", saved.getId())
                .header("X-User-Email", "devesh@example.com")
                .header("X-User-Role", "USER"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value("devesh@example.com"));
    }

    @Test
    void adminCanCreateUser() throws Exception {
        mockMvc.perform(post("/users")
                .header("X-User-Email", "admin@example.com")
                .header("X-User-Role", "ADMIN")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "Alex",
                      "email": "alex@example.com",
                      "skills": "Java",
                      "experience": "5 years",
                      "bio": "Platform engineer"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").value("Alex"));
    }

    @Test
    void nonAdminCannotListAllUsers() throws Exception {
        mockMvc.perform(get("/users")
                .header("X-User-Email", "user@example.com")
                .header("X-User-Role", "USER"))
            .andExpect(status().isForbidden());
    }
}

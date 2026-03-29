package in.capgemini.user_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public HeaderAuthFilter headerAuthFilter() {
        return new HeaderAuthFilter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) ->
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
                .accessDeniedHandler((request, response, accessDeniedException) ->
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied"))
            )
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers(
            	        "/v3/api-docs",        // ✅ ADD THIS - exact path
            	        "/v3/api-docs/**",     // existing
            	        "/swagger-ui/**",
            	        "/swagger-ui.html",
            	        "/actuator/health",
            	        "/actuator/info"
            	    ).permitAll()
            	    .anyRequest().authenticated()
            	)
            .addFilterBefore(headerAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

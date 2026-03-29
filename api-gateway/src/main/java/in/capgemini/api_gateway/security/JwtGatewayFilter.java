package in.capgemini.api_gateway.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        // ✅ STRICT BYPASS (IMPORTANT)
        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        // ❌ No token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        // ❌ Invalid token
        if (!jwtUtil.validateToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // ✅ Extract details
        String email = jwtUtil.extractEmail(token);
        String role = jwtUtil.extractRole(token);

        // ✅ Add headers
        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(builder -> builder
                        .header("X-User-Email", email)
                        .header("X-User-Role", role)
                )
                .build();

        return chain.filter(modifiedExchange);
    }

    // 🔥 CENTRALIZED PUBLIC PATH LOGIC
    private boolean isPublicPath(String path) {
        return path.startsWith("/auth/login") ||
               path.startsWith("/auth/register") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/webjars") ||
               path.startsWith("/v3/api-docs/swagger-config") ||

               // Swagger UI
               path.startsWith("/auth/swagger-ui") ||
               path.startsWith("/startup/swagger-ui") ||
               path.startsWith("/users/swagger-ui") ||
               path.startsWith("/investments/swagger-ui") ||
               path.startsWith("/teams/swagger-ui") ||
               path.startsWith("/messages/swagger-ui") ||
               path.startsWith("/notifications/swagger-ui") ||

               // API Docs
               path.startsWith("/auth/v3/api-docs") ||
               path.startsWith("/startup/v3/api-docs") ||
               path.startsWith("/users/v3/api-docs") ||
               path.startsWith("/investments/v3/api-docs") ||
               path.startsWith("/teams/v3/api-docs") ||
               path.startsWith("/messages/v3/api-docs") ||
               path.startsWith("/notifications/v3/api-docs");
    }

    @Override
    public int getOrder() {
        return -1;
    }
}

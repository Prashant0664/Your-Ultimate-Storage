package com.project.api_gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.util.List;

@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Value("${jwt.secret}")
    private String secret;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("optional");
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            boolean isOptional = config.isOptional();
            log.debug("AuthenticationFilter - optional: {}, path: {}", isOptional, exchange.getRequest().getPath());

            // 1. Check if the Authorization header is present
            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                if (isOptional) {
                    // Optional auth: proceed without user email
                    log.debug("No Authorization header, proceeding without auth (optional mode)");
                    return chain.filter(exchange);
                }
                log.warn("Missing Authorization header for request: {}", exchange.getRequest().getPath());
                return onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                if (isOptional) {
                    // Optional auth: proceed without user email
                    log.debug("Invalid Authorization header format, proceeding without auth (optional mode)");
                    return chain.filter(exchange);
                }
                log.warn("Invalid Authorization header format");
                return onError(exchange, "Invalid Authorization Header Format", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);
            log.debug("Validating token...");

            try {
                // 2. Validate Token and extract claims
                Claims claims = validateTokenAndGetClaims(token);
                String email = claims.getSubject();
                log.debug("Token validated successfully for user: {}", email);

                // 3. Add X-User-Email header before forwarding request
                ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                    .header("X-User-Email", email)
                    .build();

                ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(modifiedRequest)
                    .build();

                return chain.filter(modifiedExchange);  // Continue to downstream service
            } catch (Exception e) {
                if (isOptional) {
                    // Optional auth: proceed without user email even if token is invalid
                    log.debug("Token validation failed in optional mode, proceeding without auth: {}", e.getMessage());
                    return chain.filter(exchange);
                }
                log.error("Token validation failed: {}", e.getMessage());
                return onError(exchange, "Invalid Token", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        exchange.getResponse().setStatusCode(httpStatus);
        return exchange.getResponse().setComplete();
    }

    private Claims validateTokenAndGetClaims(String token) {
        // Use BASE64 decode to match identity-service token generation
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    @Getter
    @Setter
    public static class Config {
        /**
         * If true, authentication is optional - request proceeds even without valid token.
         * If false (default), authentication is required - returns 401 if token is missing/invalid.
         */
        private boolean optional = false;
    }
}

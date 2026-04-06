package com.nhom3.gateway.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhom3.gateway.base.BaseResponse;
import com.nhom3.gateway.service.AuthService;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class AuthenticationFilter implements GlobalFilter, Ordered {

    AuthService authService;
    ObjectMapper mapper;

    @NonFinal
    String[] publicEndpoints = {
            "/auth/login",
            "/auth/register",
            "/join-exam/join/**",
            "/join-exam/submit/**",
            "/join-exam/status/**",
    };

    @Autowired
    public AuthenticationFilter(AuthService authService, ObjectMapper mapper) {
        this.authService = authService;
        this.mapper = mapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("AuthenticationFilter executed...., path: {}", exchange.getRequest().getPath());

        if(isPublicEndpoint(exchange.getRequest())) {
            return chain.filter(exchange);
        }

        List<String> authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION);
        if(authHeader == null || authHeader.isEmpty()) {
            log.error("Authorization header is missing");
           return unauthenticated(exchange.getResponse(), "Authorization header is missing");
        }
        String token = authHeader.get(0).replace("Bearer ", "");
        return authService.introspect(token).flatMap(
                response -> {
                    if (!response.getResult().isValid()) {
                        log.error("Token is invalid");
                        return unauthenticated(exchange.getResponse(), "Token is invalid");
                    }
                    return chain.filter(exchange);
                }
        ).onErrorResume(e -> {
            log.error("Error while introspecting token: {}", e.getMessage());
            return unauthenticated(exchange.getResponse(), "Internal server error");
        }
        );
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private Mono<Void> unauthenticated(ServerHttpResponse response, String msg) {
        BaseResponse<?> baseResponse = BaseResponse.<String>builder()
                .code(HttpStatus.UNAUTHORIZED.value())
                .message(msg)
                .build();
        String json = "";
        try {
            json = mapper.writeValueAsString(baseResponse);
        } catch (Exception e) {
            log.error("Error while writing response: {}", e.getMessage());
        }
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_UTF8_VALUE);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(json.getBytes())));
    }

    private boolean isPublicEndpoint(ServerHttpRequest request) {
        AntPathMatcher matcher = new AntPathMatcher();
        String path = request.getURI().getPath();
        return Arrays.stream(publicEndpoints)
                .anyMatch(endpoint -> matcher.match(endpoint, path));
    }

}

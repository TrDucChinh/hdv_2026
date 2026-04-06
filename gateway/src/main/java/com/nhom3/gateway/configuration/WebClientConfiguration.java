package com.nhom3.gateway.configuration;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import com.nhom3.gateway.client.AuthClient;

@Configuration
public class WebClientConfiguration {

    // ✅ Lấy URL từ docker-compose (AUTH_SERVICE_URI)
    @Value("${AUTH_SERVICE_URI}")
    private String authServiceUri;

    // ✅ WebClient dùng cho Auth Service
    @Bean
    WebClient webClient() {
        return WebClient.builder()
                .baseUrl(authServiceUri)
                .build();
    }

    // ✅ Tạo AuthClient từ WebClient
    @Bean
    AuthClient authClient(WebClient webClient) {
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(
                WebClientAdapter.create(webClient)
        ).build();

        return factory.createClient(AuthClient.class);
    }

    @Bean
    CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("*"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}

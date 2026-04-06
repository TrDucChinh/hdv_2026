package com.nhom3.authservice.configuration;

import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity
public class SecurityConfig {

    @Value("${jwt.signerKey}")
    @NonFinal
    protected String SIGNER_KEY;

//    private final CustomJwtDecoder customJwtDecoder;

//    private final String[] PUBLIC_ENDPOINT = {
//            "api/auth/login", "api/auth/register/student", "api/auth/register/teacher",
//            "api/auth/refresh","swagger-ui/**","v3/api-docs/**",
//            "api/auth/register"
//    };
//
//
//    @Autowired
//    public SecurityConfig(CustomJwtDecoder customJwtDecoder) {
//        this.customJwtDecoder = customJwtDecoder;
//    }
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
//        httpSecurity.authorizeHttpRequests(request ->
//                request.requestMatchers(HttpMethod.POST, PUBLIC_ENDPOINT).permitAll()
//                        .requestMatchers(HttpMethod.GET, PUBLIC_ENDPOINT).permitAll()
//                        .anyRequest()
//                        .authenticated()
//
//        );
//        httpSecurity.csrf(AbstractHttpConfigurer::disable);
//
//        httpSecurity.oauth2ResourceServer(oauth2 ->
//                oauth2.jwt(jwtConfigurer ->
//                        jwtConfigurer.decoder(customJwtDecoder)
//                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
//                )
//        );
//        return httpSecurity.build();
//    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }


//    @Bean
//    JwtAuthenticationConverter jwtAuthenticationConverter() {
//        JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
//        jwtGrantedAuthoritiesConverter.setAuthorityPrefix("");
//        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
//        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);
//        return jwtAuthenticationConverter;
//    }
}

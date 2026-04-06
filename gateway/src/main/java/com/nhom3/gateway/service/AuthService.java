package com.nhom3.gateway.service;

import com.nhom3.gateway.base.BaseResponse;
import com.nhom3.gateway.client.AuthClient;
import com.nhom3.gateway.dto.IntrospectRequest;
import com.nhom3.gateway.dto.IntrospectResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {

    AuthClient authClient;

    public Mono<BaseResponse<IntrospectResponse>> introspect(String token) {
        return authClient.introspect(IntrospectRequest.builder().token(token).build());
    }

}

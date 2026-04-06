package com.nhom3.gateway.client;

import com.nhom3.gateway.base.BaseResponse;
import com.nhom3.gateway.dto.IntrospectRequest;
import com.nhom3.gateway.dto.IntrospectResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;
import reactor.core.publisher.Mono;

@Component
public interface AuthClient {
    @PostExchange(url = "api/v1/auth/introspect", accept = "application/json", contentType = "application/json")
    Mono<BaseResponse<IntrospectResponse>> introspect(@RequestBody IntrospectRequest request);
}

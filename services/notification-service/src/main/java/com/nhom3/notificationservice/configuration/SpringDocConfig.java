package com.nhom3.notificationservice.configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(
        name = "Bearer Authentication", // Tên của security scheme (tùy ý đặt)
        type = SecuritySchemeType.HTTP, // Loại security scheme là HTTP
        bearerFormat = "JWT", // Định dạng bearer token là JWT
        scheme = "bearer", // Scheme là "bearer" (cho Authorization: Bearer ...)
        in = SecuritySchemeIn.HEADER // Token sẽ được truyền trong header
)
public class SpringDocConfig { // Có thể đặt trong SecurityConfig hoặc class cấu hình SpringDoc riêng

}

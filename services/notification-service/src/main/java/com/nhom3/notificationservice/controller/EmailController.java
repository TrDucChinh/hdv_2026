package com.nhom3.notificationservice.controller;

import com.nhom3.notification.NotificationEvent;
import com.nhom3.notificationservice.base.BaseResponse;
import com.nhom3.notificationservice.dto.*;
import com.nhom3.notificationservice.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController()
@RequestMapping("/api/v1/email")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Email Controller", description = "APIs for email management")
public class EmailController {
    EmailService emailService;

    @Operation(summary = "Send email")
    @PostMapping("/send")
    BaseResponse<EmailResponse> sendEmail(@RequestBody SendEmailRequest request) {
        return BaseResponse.<EmailResponse>builder()
                .result(emailService.sendEmail(request))
                .build();
    }

    @KafkaListener(topics = "notification-kafka-topic")
    public void listen(NotificationEvent message) {
        log.info("Received notification message: {}", message);
        RecipientRequest recipient = RecipientRequest.builder()
                .email(message.getRecipient())
                .name(message.getRecipient())
                .build();

        emailService.sendEmail(
                SendEmailRequest.builder()
                        .to(recipient)
                        .subject(message.getSubject())
                        .htmlContent("<h1>" + message.getMessage() + "</h1>")
                        .build()
        );
    }

}

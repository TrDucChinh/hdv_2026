package com.nhom3.notificationservice.service;

import com.nhom3.notificationservice.client.EmailClient;
import com.nhom3.notificationservice.dto.*;
import com.nhom3.notificationservice.exception.AppException;
import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class EmailService {
    EmailClient emailClient;


    @Value("${mail.key}")
    @NonFinal
    protected String MAIL_KEY;

    @Value("${mail.sender.email}")
    @NonFinal
    String senderEmail;

    @Value("${mail.sender.name}")
    @NonFinal
    String senderName;

    @Autowired
    public EmailService(EmailClient emailClient) {
        this.emailClient = emailClient;
    }

    public EmailResponse sendEmail(SendEmailRequest request) {
        try {
            log.info("Sending email to: {}", request.getTo());
            SenderRequest senderRequest = SenderRequest.builder()
                    .email(senderEmail)
                    .name(senderName)
                    .build();
            List<RecipientRequest> requests = List.of(request.getTo());
            EmailResponse emailResponse = emailClient.sendEmail(MAIL_KEY,
                    EmailRequest.builder()
                            .sender(senderRequest)
                            .to(requests)
                            .subject(request.getSubject())
                            .htmlContent(request.getHtmlContent())
                            .build());
            log.info("Email sent with message ID: {}", emailResponse.getMessageId());
            return emailResponse;
        } catch (FeignException e ) {
            log.error("Error sending email: {}", e.getMessage());
            throw new AppException("Failed to send email" + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error: {}", e.getMessage());
            throw new AppException("Unexpected error occurred" + e.getMessage());
        }
    }
}

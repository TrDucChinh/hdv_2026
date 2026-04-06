package com.nhom3.notificationservice.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class SendEmailRequest {
    RecipientRequest to;
    String subject;
    String htmlContent;
}

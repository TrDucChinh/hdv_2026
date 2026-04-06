package com.nhom3.scoreservice.dto;

import com.nhom3.scoreservice.entity.Answer;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class HistoryResponse {
    long id;

    String username;

    Long examId;

    Long score;

    private List<AnswerResponse> answers;
}

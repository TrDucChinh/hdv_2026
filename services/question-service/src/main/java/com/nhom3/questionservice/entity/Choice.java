package com.nhom3.questionservice.entity;


import com.nhom3.questionservice.enums.AnswerLabel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "choice")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class Choice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    Question question;

    @Enumerated(EnumType.STRING)
    @Column(name = "choice_label", nullable = false)
    AnswerLabel choiceLabel;

    @Column(name = "answer_text", columnDefinition = "TEXT")
    String answerText;

    @Column(name = "answer_image_url", columnDefinition = "TEXT")
    String answerImageUrl;

    @Column(name = "is_correct", nullable = false)
    Boolean isCorrect;

}

package com.nhom3.scoreservice.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "answer")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class Answer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;

    @Column(name = "question_id")
    Long questionId;

    @Column(name = "choice_id")
    Long choiceId;

    @Column(name = "correct")
    Boolean correct;

    @Column(name = "student_answer")
    String studentAnswer;

    @Column(name = "question")
    String question;

    @ManyToOne
    @JoinColumn(name = "history_id", nullable = false)
    private History history;

}

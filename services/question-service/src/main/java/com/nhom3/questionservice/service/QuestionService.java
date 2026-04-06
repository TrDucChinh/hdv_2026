package com.nhom3.questionservice.service;

import com.nhom3.questionservice.dto.choice.ChoiceResponse;
import com.nhom3.questionservice.dto.question.AnswerResponse;
import com.nhom3.questionservice.dto.question.QuestionCreateRequest;
import com.nhom3.questionservice.dto.question.QuestionResponse;
import com.nhom3.questionservice.entity.Choice;
import com.nhom3.questionservice.entity.Question;
import com.nhom3.questionservice.exception.AppException;
import com.nhom3.questionservice.repository.ChoiceRepository;
import com.nhom3.questionservice.repository.QuestionRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class QuestionService {
    QuestionRepository questionRepository;
    ChoiceRepository choiceRepository;

    @Autowired
    public QuestionService(QuestionRepository questionRepository, ChoiceRepository choiceRepository) {
        this.questionRepository = questionRepository;
        this.choiceRepository = choiceRepository;
    }

    @Transactional
    public QuestionResponse createQuestion(QuestionCreateRequest request) {
        Question question = new Question();
        question.setExamId(request.getExamId());
        question.setQuestionText(request.getQuestionText());
        question.setQuestionImageUrl(request.getQuestionImageUrl());

        List<Choice> choices = request.getChoices().stream()
            .map(choiceRequest -> {
                Choice choice = new Choice();
                choice.setChoiceLabel(choiceRequest.getChoiceLabel());
                choice.setAnswerText(choiceRequest.getAnswerText());
                choice.setAnswerImageUrl(choiceRequest.getAnswerImageUrl());
                choice.setIsCorrect(choiceRequest.getIsCorrect());
                choice.setQuestion(question);
                return choice;
            })
            .toList();
        question.setAnswerChoices(choices);
        Question savedQuestion = questionRepository.save(question);

        QuestionResponse questionResponse = QuestionResponse.builder()
                .id(savedQuestion.getId())
                .examId(savedQuestion.getExamId())
                .questionText(savedQuestion.getQuestionText())
                .questionImageUrl(savedQuestion.getQuestionImageUrl())
                .choices(
                        savedQuestion.getAnswerChoices().stream()
                        .map(choice -> ChoiceResponse.builder()
                            .id(choice.getId())
                            .choiceLabel(choice.getChoiceLabel())
                            .answerText(choice.getAnswerText())
                            .answerImageUrl(choice.getAnswerImageUrl())
                            .build())
                        .toList()
                )
                .build();
        return questionResponse;
    }

    public QuestionResponse getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
            .orElseThrow(() -> new AppException("Question not found"));
        QuestionResponse questionResponse = QuestionResponse.builder()
            .id(question.getId())
            .examId(question.getExamId())
            .questionText(question.getQuestionText())
            .questionImageUrl(question.getQuestionImageUrl())
            .choices(
                question.getAnswerChoices().stream()
                        .map(choice -> ChoiceResponse.builder()
                                .id(choice.getId())
                                .choiceLabel(choice.getChoiceLabel())
                                .answerText(choice.getAnswerText())
                                .answerImageUrl(choice.getAnswerImageUrl())
                                .build())
                        .toList()
            )
            .build();
        return questionResponse;
    }

    public List<QuestionResponse> getAllQuestionsByExamId(Long examId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        return questions.stream()
            .map(question -> {
                return QuestionResponse.builder()
                    .id(question.getId())
                    .examId(question.getExamId())
                    .questionText(question.getQuestionText())
                    .questionImageUrl(question.getQuestionImageUrl())
                    .choices(
                            question.getAnswerChoices().stream()
                            .map(choice -> ChoiceResponse.builder()
                                .id(choice.getId())
                                .choiceLabel(choice.getChoiceLabel())
                                .answerText(choice.getAnswerText())
                                .answerImageUrl(choice.getAnswerImageUrl())
                                .build())
                            .toList()
                    )
                    .build();
            })
            .toList();

    }

    public List<AnswerResponse> getAnswersByExamId(Long examId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        List<AnswerResponse> answers = new ArrayList<>();
        questions.forEach(question -> {
            Choice correctChoice = question.getAnswerChoices().stream()
                    .filter(Choice::getIsCorrect)
                    .findFirst()
                    .orElse(null);
            if (correctChoice != null) {
                answers.add(
                        AnswerResponse.builder()
                                .questionId(question.getId())
                                .question(question.getQuestionText())
                                .choiceId(correctChoice.getId())
                                .correctAnswer(correctChoice.getChoiceLabel())
                                .build()
                );
            }
        });

        return answers;
    }




}

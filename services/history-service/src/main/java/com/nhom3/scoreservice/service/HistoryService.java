package com.nhom3.scoreservice.service;

import com.nhom3.scoreservice.dto.AnswerRequest;
import com.nhom3.scoreservice.dto.AnswerResponse;
import com.nhom3.scoreservice.dto.HistoryResponse;
import com.nhom3.scoreservice.entity.Answer;
import com.nhom3.scoreservice.entity.History;
import com.nhom3.scoreservice.exception.AppException;
import com.nhom3.scoreservice.repository.AnswerRepository;
import com.nhom3.scoreservice.repository.HistoryRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class HistoryService {

    AnswerRepository answerRepository;
    HistoryRepository historyRepository;

    @Autowired
    public HistoryService(AnswerRepository answerRepository, HistoryRepository historyRepository) {
        this.answerRepository = answerRepository;
        this.historyRepository = historyRepository;
    }

    public HistoryResponse createHistory(String username, Long examId) {
        log.info("Creating history for username: {}, examId: {}", username, examId);
        History history = History.builder()
                .username(username)
                .examId(examId)
                .score(0L)
                .answers(List.of())
                .build();
        history = historyRepository.save(history);
        return HistoryResponse.builder()
                .id(history.getId())
                .username(history.getUsername())
                .examId(history.getExamId())
                .score(history.getScore())
                .build();
    }

    public HistoryResponse updateHistory(Long historyId, AnswerRequest answerRequest) {
        History history = historyRepository.findById(historyId).orElseThrow(
                () -> new AppException("History not found")
        );
        Answer answer = Answer.builder()
                .questionId(answerRequest.getQuestionId())
                .choiceId(answerRequest.getChoiceId())
                .correct(answerRequest.isCorrect())
                .history(history)
                .studentAnswer(answerRequest.getStudentAnswer())
                .question(answerRequest.getQuestion())
                .build();
        history.getAnswers().add(answer);
        history.setScore(history.getScore() + (answerRequest.isCorrect() ? 1 : 0));
        history = historyRepository.save(history);


        return HistoryResponse.builder()
                .id(history.getId())
                .username(history.getUsername())
                .examId(history.getExamId())
                .score(history.getScore())
                .answers(history.getAnswers().stream()
                        .map(ans -> AnswerResponse.builder()
                                .id(ans.getId())
                                .questionId(ans.getQuestionId())
                                .choiceId(ans.getChoiceId())
                                .correct(ans.getCorrect())
                                .studentAnswer(ans.getStudentAnswer())
                                .question(ans.getQuestion())
                                .build())
                        .toList())
                .build();
    }

    public HistoryResponse getHistory(Long historyId) {
        History history = historyRepository.findById(historyId).orElseThrow(
                () -> new AppException("History not found")
        );
        return HistoryResponse.builder()
                .id(history.getId())
                .username(history.getUsername())
                .examId(history.getExamId())
                .score(history.getScore())
                .answers(history.getAnswers().stream()
                        .map(ans -> AnswerResponse.builder()
                                .id(ans.getId())
                                .questionId(ans.getQuestionId())
                                .choiceId(ans.getChoiceId())
                                .correct(ans.getCorrect())
                                .build())
                        .toList())
                .build();
    }
}

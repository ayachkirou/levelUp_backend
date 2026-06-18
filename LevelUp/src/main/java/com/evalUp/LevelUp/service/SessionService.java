package com.evalUp.LevelUp.service;

import com.evalUp.LevelUp.dto.QuestionDto;
import com.evalUp.LevelUp.dto.QuestionRequest;
import com.evalUp.LevelUp.dto.SessionCreateRequest;
import com.evalUp.LevelUp.dto.SessionDto;
import com.evalUp.LevelUp.dto.SessionSummaryDto;
import com.evalUp.LevelUp.entity.Question;
import com.evalUp.LevelUp.entity.QuestionType;
import com.evalUp.LevelUp.entity.Session;
import com.evalUp.LevelUp.entity.SessionStatus;
import com.evalUp.LevelUp.exception.ResourceNotFoundException;
import com.evalUp.LevelUp.repository.SessionRepository;
import com.evalUp.LevelUp.repository.StudentResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@Transactional
public class SessionService {

    private final SessionRepository sessionRepository;
    private final StudentResponseRepository responseRepository;

    public SessionService(SessionRepository sessionRepository, StudentResponseRepository responseRepository) {
        this.sessionRepository = sessionRepository;
        this.responseRepository = responseRepository;
    }

    public List<SessionSummaryDto> listSessions() {
        return sessionRepository.findAll().stream()
            .map(session -> {
                int responseCount = responseRepository.countBySessionId(session.getId());
                int averageScore = 0;
                if (responseCount > 0) {
                    List<com.evalUp.LevelUp.entity.StudentResponse> responses = responseRepository.findBySessionIdOrderBySubmittedAtDesc(session.getId());
                    double totalScore = responses.stream()
                        .mapToDouble(resp -> {
                            long correct = resp.getAnswers().stream().filter(a -> Boolean.TRUE.equals(a.getIsCorrect())).count();
                            int totalQ = Math.max(1, resp.getAnswers().size());
                            return (correct / (double) totalQ) * 100;
                        })
                        .sum();
                    averageScore = (int) Math.round(totalScore / responseCount);
                }
                
                return new SessionSummaryDto(
                    session.getId(),
                    session.getTitle(),
                    session.getSubject(),
                    session.getCreatedAt().toString(),
                    session.getStatus().name().toLowerCase(),
                    session.getQuestions().size(),
                    responseCount,
                    averageScore
                );
            })
            .collect(Collectors.toList());
    }

    public SessionDto getSession(String sessionId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + sessionId));
        return toDto(session);
    }

    public SessionDto createSession(SessionCreateRequest request) {
        String sessionId = UUID.randomUUID().toString();
        Session session = Session.builder()
            .id(sessionId)
            .title(request.getTitle())
            .subject(request.getSubject())
            .createdAt(Instant.now())
            .status(SessionStatus.ACTIVE)
            .build();

        List<Question> questions = IntStream.range(0, request.getQuestions().size())
            .mapToObj(index -> {
                Question question = toEntity(request.getQuestions().get(index));
                question.setPosition(index);
                question.setSession(session);
                return question;
            })
            .collect(Collectors.toList());
        session.setQuestions(questions);

        Session saved = sessionRepository.save(session);
        return toDto(saved);
    }

    public void closeSession(String sessionId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + sessionId));
        session.setStatus(SessionStatus.CLOSED);
        sessionRepository.save(session);
    }

    public void deleteSession(String sessionId) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + sessionId));
        sessionRepository.delete(session);
    }

    private SessionDto toDto(Session session) {
        List<QuestionDto> questions = session.getQuestions().stream()
            .sorted((a, b) -> a.getPosition().compareTo(b.getPosition()))
            .map(q -> new QuestionDto(
                q.getId(),
                q.getText(),
                q.getType().name().toLowerCase(),
                q.getChoices(),
                q.getCorrectChoice(),
                q.getPosition(),
                q.getCorrectResponse()
            ))
            .collect(Collectors.toList());

        return new SessionDto(
            session.getId(),
            session.getTitle(),
            session.getSubject(),
            session.getCreatedAt().toString(),
            session.getStatus().name().toLowerCase(),
            questions
        );
    }

    private Question toEntity(QuestionRequest request) {
        QuestionType type = "mcq".equalsIgnoreCase(request.getType()) ? QuestionType.MCQ : QuestionType.OPEN;
        return Question.builder()
            .id(UUID.randomUUID().toString())
            .position(0)
            .text(request.getText())
            .type(type)
            .choices(request.getChoices() != null ? request.getChoices() : List.of())
            .correctChoice(request.getCorrectChoice())
            .correctResponse(request.getCorrectResponse())
            .build();
    }
}

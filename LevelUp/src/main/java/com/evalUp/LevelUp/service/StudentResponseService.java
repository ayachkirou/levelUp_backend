package com.evalUp.LevelUp.service;

import com.evalUp.LevelUp.dto.AnswerDto;
import com.evalUp.LevelUp.dto.StudentResponseCreateRequest;
import com.evalUp.LevelUp.dto.StudentResultDto;
import com.evalUp.LevelUp.dto.StudentResponseDto;
import com.evalUp.LevelUp.entity.Answer;
import com.evalUp.LevelUp.entity.Question;
import com.evalUp.LevelUp.entity.Session;
import com.evalUp.LevelUp.entity.StudentResponse;
import com.evalUp.LevelUp.exception.ResourceNotFoundException;
import com.evalUp.LevelUp.repository.SessionRepository;
import com.evalUp.LevelUp.repository.StudentResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentResponseService {

    private final StudentResponseRepository responseRepository;
    private final SessionRepository sessionRepository;

    public StudentResponseService(StudentResponseRepository responseRepository, SessionRepository sessionRepository) {
        this.responseRepository = responseRepository;
        this.sessionRepository = sessionRepository;
    }

    public StudentResponseDto submitResponse(StudentResponseCreateRequest request) {
        Session session = sessionRepository.findById(request.getSessionId())
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + request.getSessionId()));

        Map<String, Question> questionById = new java.util.HashMap<>();
        if (session.getQuestions() != null) {
            for (Question q : session.getQuestions()) {
                if (q.getId() != null) {
                    questionById.put(q.getId(), q);
                }
            }
        }

        StudentResponse response = StudentResponse.builder()
            .id(UUID.randomUUID().toString())
            .session(session)
            .studentName(request.getStudentName())
            .submittedAt(Instant.now())
            .synced(Boolean.TRUE.equals(request.getSynced()))
            .build();

        List<Answer> answers = request.getAnswers().stream()
            .map(dto -> {
                Question question = questionById.get(dto.getQuestionId());
                Boolean isCorrect = null;
                if (question != null) {
                    if (question.getType() == com.evalUp.LevelUp.entity.QuestionType.MCQ && question.getCorrectChoice() != null) {
                        isCorrect = String.valueOf(question.getCorrectChoice()).equals(dto.getValue());
                    } else if (question.getType() == com.evalUp.LevelUp.entity.QuestionType.OPEN && question.getCorrectResponse() != null && !question.getCorrectResponse().isBlank()) {
                        isCorrect = checkIntelligentMatch(dto.getValue(), question.getCorrectResponse());
                    }
                }
                return Answer.builder()
                    .id(UUID.randomUUID().toString())
                    .studentResponse(response)
                    .questionId(dto.getQuestionId())
                    .value(dto.getValue())
                    .isCorrect(isCorrect)
                    .build();
            })
            .collect(Collectors.toList());

        answers.forEach(response::addAnswer);
        StudentResponse saved = responseRepository.save(response);

        return StudentResponseDto.builder()
            .id(saved.getId())
            .sessionId(session.getId())
            .studentName(saved.getStudentName())
            .submittedAt(saved.getSubmittedAt().toString())
            .synced(saved.isSynced())
            .answers(saved.getAnswers().stream()
                .map(a -> new AnswerDto(a.getQuestionId(), a.getValue(), a.getIsCorrect()))
                .collect(Collectors.toList()))
            .build();
    }

    public List<StudentResultDto> getResults(String sessionId) {
        sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + sessionId));

        return responseRepository.findBySessionIdOrderBySubmittedAtDesc(sessionId).stream()
            .map(response -> {
                List<AnswerDto> answers = response.getAnswers().stream()
                    .map(answer -> new AnswerDto(answer.getQuestionId(), answer.getValue(), answer.getIsCorrect()))
                    .collect(Collectors.toList());
                int correct = (int) response.getAnswers().stream().filter(a -> Boolean.TRUE.equals(a.getIsCorrect())).count();
                int totalQuestions = Math.max(1, response.getAnswers().size());
                int scorePercent = (int) Math.round((correct / (double) totalQuestions) * 100);
                String level = computeLevel(scorePercent);
                return new StudentResultDto(
                    response.getId(),
                    response.getStudentName(),
                    totalQuestions,
                    correct,
                    scorePercent,
                    level,
                    answers,
                    response.getSubmittedAt().toString()
                );
            })
            .collect(Collectors.toList());
    }

    public List<StudentResponse> getResponses(String sessionId) {
        sessionRepository.findById(sessionId)
            .orElseThrow(() -> new ResourceNotFoundException("Session introuvable: " + sessionId));
        return responseRepository.findBySessionIdOrderBySubmittedAtDesc(sessionId);
    }

    private String computeLevel(int scorePercent) {
        if (scorePercent >= 80) {
            return "good";
        }
        if (scorePercent >= 50) {
            return "average";
        }
        return "weak";
    }

    private boolean checkIntelligentMatch(String studentValue, String referenceValue) {
        if (studentValue == null || referenceValue == null) return false;

        String normalizedStudent = normalize(studentValue);
        String normalizedReference = normalize(referenceValue);

        // Split reference into words and check if each significant word (>= 2 chars) is in student answer
        String[] keywords = normalizedReference.split("\\s+");
        for (String word : keywords) {
            if (word.length() > 2) { // Only check significant words
                if (!normalizedStudent.contains(word)) {
                    return false;
                }
            }
        }

        // If the reference is very short (e.g. 1 word), do a direct match check
        if (normalizedReference.length() <= 3) {
            return normalizedStudent.equals(normalizedReference) || normalizedStudent.contains(normalizedReference);
        }

        return true;
    }

    private String normalize(String input) {
        if (input == null) return "";
        // Lowercase
        String normalized = input.toLowerCase().trim();
        // Remove accents
        normalized = java.text.Normalizer.normalize(normalized, java.text.Normalizer.Form.NFD);
        normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
        // Remove punctuation to keep only alphanum and spaces
        normalized = normalized.replaceAll("[^a-z0-9\\s]", " ");
        return normalized.replaceAll("\\s+", " ").trim();
    }
}

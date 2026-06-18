package com.evalUp.LevelUp.controller;

import com.evalUp.LevelUp.dto.StudentResponseCreateRequest;
import com.evalUp.LevelUp.dto.StudentResponseDto;
import com.evalUp.LevelUp.entity.StudentResponse;
import com.evalUp.LevelUp.service.StudentResponseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/responses")
public class ResponseController {

    private final StudentResponseService studentResponseService;

    public ResponseController(StudentResponseService studentResponseService) {
        this.studentResponseService = studentResponseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponseDto submitResponse(@Valid @RequestBody StudentResponseCreateRequest request) {
        return studentResponseService.submitResponse(request);
    }

    @GetMapping("/session/{sessionId}")
    public List<StudentResponseDto> getResponsesForSession(@PathVariable String sessionId) {
        return studentResponseService.getResults(sessionId).stream()
            .map(r -> StudentResponseDto.builder()
                .id(r.getResponseId())
                .sessionId(sessionId)
                .studentName(r.getStudentName())
                .submittedAt(r.getSubmittedAt())
                .synced(true)
                .answers(r.getAnswers())
                .build())
            .collect(java.util.stream.Collectors.toList());
    }
}

package com.evalUp.LevelUp.controller;

import com.evalUp.LevelUp.dto.SessionCreateRequest;
import com.evalUp.LevelUp.dto.SessionDto;
import com.evalUp.LevelUp.dto.SessionSummaryDto;
import com.evalUp.LevelUp.dto.StudentResultDto;
import com.evalUp.LevelUp.service.SessionService;
import com.evalUp.LevelUp.service.StudentResponseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;
    private final StudentResponseService studentResponseService;

    public SessionController(SessionService sessionService, StudentResponseService studentResponseService) {
        this.sessionService = sessionService;
        this.studentResponseService = studentResponseService;
    }

    @GetMapping
    public List<SessionSummaryDto> listSessions() {
        return sessionService.listSessions();
    }

    @GetMapping("/{sessionId}")
    public SessionDto getSession(@PathVariable String sessionId) {
        return sessionService.getSession(sessionId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionDto createSession(@Valid @RequestBody SessionCreateRequest request) {
        return sessionService.createSession(request);
    }

    @PostMapping("/{sessionId}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void closeSession(@PathVariable String sessionId) {
        sessionService.closeSession(sessionId);
    }

    @DeleteMapping("/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(@PathVariable String sessionId) {
        sessionService.deleteSession(sessionId);
    }

    @GetMapping("/{sessionId}/results")
    public List<StudentResultDto> getSessionResults(@PathVariable String sessionId) {
        return studentResponseService.getResults(sessionId);
    }
}

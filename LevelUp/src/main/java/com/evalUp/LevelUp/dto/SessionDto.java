package com.evalUp.LevelUp.dto;

import java.util.List;

public class SessionDto {

    private String id;
    private String title;
    private String subject;
    private String createdAt;
    private String status;
    private List<QuestionDto> questions;

    public SessionDto() {
    }

    public SessionDto(String id, String title, String subject, String createdAt, String status, List<QuestionDto> questions) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.createdAt = createdAt;
        this.status = status;
        this.questions = questions;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<QuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionDto> questions) {
        this.questions = questions;
    }
}

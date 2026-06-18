package com.evalUp.LevelUp.dto;

public class SessionSummaryDto {

    private String id;
    private String title;
    private String subject;
    private String createdAt;
    private String status;
    private int questionCount;
    private int responseCount;
    private int averageScore;

    public SessionSummaryDto() {
    }

    public SessionSummaryDto(String id, String title, String subject, String createdAt, String status, int questionCount, int responseCount, int averageScore) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.createdAt = createdAt;
        this.status = status;
        this.questionCount = questionCount;
        this.responseCount = responseCount;
        this.averageScore = averageScore;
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

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public void setResponseCount(int responseCount) {
        this.responseCount = responseCount;
    }

    public int getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(int averageScore) {
        this.averageScore = averageScore;
    }
}

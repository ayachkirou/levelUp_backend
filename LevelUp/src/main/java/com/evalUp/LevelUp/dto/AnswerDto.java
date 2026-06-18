package com.evalUp.LevelUp.dto;

public class AnswerDto {

    private String questionId;
    private String value;
    private Boolean isCorrect;

    public AnswerDto() {
    }

    public AnswerDto(String questionId, String value, Boolean isCorrect) {
        this.questionId = questionId;
        this.value = value;
        this.isCorrect = isCorrect;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
}

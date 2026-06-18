package com.evalUp.LevelUp.dto;

import java.util.List;

public class QuestionDto {

    private String id;
    private String text;
    private String type;
    private List<String> choices;
    private Integer correctChoice;
    private Integer order;
    private String correctResponse;

    public QuestionDto() {
    }

    public QuestionDto(String id, String text, String type, List<String> choices, Integer correctChoice, Integer order, String correctResponse) {
        this.id = id;
        this.text = text;
        this.type = type;
        this.choices = choices;
        this.correctChoice = correctChoice;
        this.order = order;
        this.correctResponse = correctResponse;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getChoices() {
        return choices;
    }

    public void setChoices(List<String> choices) {
        this.choices = choices;
    }

    public Integer getCorrectChoice() {
        return correctChoice;
    }

    public void setCorrectChoice(Integer correctChoice) {
        this.correctChoice = correctChoice;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public String getCorrectResponse() {
        return correctResponse;
    }

    public void setCorrectResponse(String correctResponse) {
        this.correctResponse = correctResponse;
    }
}

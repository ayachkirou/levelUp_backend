package com.evalUp.LevelUp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponseDto {
    private String id;
    private String sessionId;
    private String studentName;
    private String submittedAt;
    private boolean synced;
    private List<AnswerDto> answers;
}

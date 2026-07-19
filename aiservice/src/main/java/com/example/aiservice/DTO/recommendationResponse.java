package com.example.aiservice.DTO;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.List;

@Data
@RequiredArgsConstructor
public class recommendationResponse {

    private String id;

    private String activityId;

    private String userId;

    private String recommendation;

    private List<String> improvements;

//    private List<String> suggestions;

    private List<String> safety;

    private List<String> nextWorkoutSuggestion;

    private List<String> recovery;

    private String fitnessScore;

    private String riskAssessment;



    private LocalDateTime createdAt;

}

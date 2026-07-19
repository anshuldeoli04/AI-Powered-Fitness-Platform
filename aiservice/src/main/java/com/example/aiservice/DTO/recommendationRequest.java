package com.example.aiservice.DTO;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class recommendationRequest {

    private String activityId;
    private String userId;
}

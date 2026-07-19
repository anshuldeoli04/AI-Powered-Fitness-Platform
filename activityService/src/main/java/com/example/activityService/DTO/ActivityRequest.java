package com.example.activityService.DTO;

import com.example.activityService.Entity.ActivityType;
import lombok.Data;


import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ActivityRequest {


    private String userId;

    private ActivityType type;

    private Integer duration;

    private Integer caloriesBurned;

    private LocalDateTime startAt;


    private Map<String, Object> additionalMatrix;



}

package com.example.activityService.DTO;

import com.example.activityService.Entity.ActivityType;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;


import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ActivityResponse {

    private String id;

    private String userId;

    private ActivityType type;

    private Integer duration;


    private Integer caloriesBurned;

    private LocalDateTime startAt;


    private Map<String, Object> additionalMatrix;

    private String recommendation;

    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


}

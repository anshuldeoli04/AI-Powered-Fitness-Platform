package com.example.activityService.Service;

import com.example.activityService.DTO.ActivityRequest;
import com.example.activityService.DTO.ActivityResponse;
import com.example.activityService.Entity.Activity;
import com.example.activityService.Entity.Recommendation;
import com.example.activityService.Repository.ActivityRepository;
import com.example.activityService.Repository.RecommendationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import javax.sql.rowset.RowSetWarning;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final RecommendationRepository recommendationRepository;
    private final UserValidationService userValidationService;

    private final KafkaTemplate<String, Activity> kafkaTemplate;

    @Value("${kafka.topic.name}")
    private String topicName;

    public ActivityResponse trackActivity(ActivityRequest request) {

       boolean isValidUser= userValidationService.validateUser(request.getUserId());

       if(!isValidUser){
           throw new RuntimeException("Invalid user : " + request.getUserId());
       }
        Activity activity = Activity.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .duration(request.getDuration())
                .caloriesBurned(request.getCaloriesBurned())
                .startAt(request.getStartAt())
                .additionalMatrix(request.getAdditionalMatrix())
                .build();

        Activity savedActivity = activityRepository.save(activity);


        try{
            kafkaTemplate.send(topicName, savedActivity.getUserId(), savedActivity);
        }catch (Exception e){
            e.printStackTrace();
        }

        return mapToResponse(savedActivity);
    }

    private ActivityResponse mapToResponse(Activity activity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(activity.getId());
        response.setUserId(activity.getUserId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setAdditionalMatrix(activity.getAdditionalMatrix());
        response.setStartAt(activity.getStartAt());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());
        response.setRecommendation(activity.getRecommendation());

        return response;
    }

    public List<ActivityResponse> getUserActivities(String userId) {
       List<Activity> activityList=activityRepository.findByUserId(userId);
        return  activityList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ActivityResponse getActivityById(String id, String userId) {
       Activity activity = activityRepository.findById(id)
               .orElseThrow(() -> new RuntimeException("Activity not found: " + id));
        
       if (!activity.getUserId().equals(userId)) {
           throw new RuntimeException("Unauthorized access to activity");
       }

       // Fetch recommendation from same MongoDB if not already set
       if (activity.getRecommendation() == null) {
           Optional<Recommendation> rec = recommendationRepository.findByActivityId(id);
           if (rec.isPresent()) {
               activity.setRecommendation(rec.get().getRecommendation());
               activityRepository.save(activity);
           }
       }
        
       return mapToResponse(activity);
    }

}

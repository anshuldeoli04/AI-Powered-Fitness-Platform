package com.example.aiservice.Controller;

import com.example.aiservice.Entity.recommendation;
import com.example.aiservice.Service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<recommendation>> getUserRecommendation(@PathVariable String userId ){
        return  ResponseEntity.ok(recommendationService.getUserRecommendation(userId));
    }


//    // Fixed mapping: remove extra spaces so endpoint is /api/recommendations/activity/{activityId}
//    @GetMapping("/activity/{activityId}")
//    public ResponseEntity<recommendation> getActivityRecommendation(@PathVariable String activityId){
//        return ResponseEntity.ok(recommendationService.getActivityRecommendation(activityId));
//    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<?> getActivityRecommendation(@PathVariable String activityId) {

        recommendation rec = recommendationService.getActivityRecommendation(activityId);

        if (rec == null) {
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(Map.of(
                            "status", "PROCESSING",
                            "message", "AI Recommendation is being generated"
                    ));
        }

        return ResponseEntity.ok(rec);

    }
}

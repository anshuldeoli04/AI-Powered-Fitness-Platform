package com.example.aiservice.Service;

import com.example.aiservice.Entity.recommendation;
import com.example.aiservice.Repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;


    public List<recommendation> getUserRecommendation(String userId) {
        return  recommendationRepository.findByUserId(userId);

    }

    public recommendation getActivityRecommendation(String activityId) {
        return recommendationRepository
                .findByActivityId(activityId)
                .orElse(null);
    }
}

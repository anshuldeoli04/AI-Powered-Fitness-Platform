package com.example.activityService.Repository;

import com.example.activityService.Entity.Recommendation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RecommendationRepository extends MongoRepository<Recommendation, String> {
    
    Optional<Recommendation> findByActivityId(String activityId);
}

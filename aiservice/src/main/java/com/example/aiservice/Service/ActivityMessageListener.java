package com.example.aiservice.Service;

import com.example.aiservice.Entity.Activity;
import com.example.aiservice.Entity.recommendation;
import com.example.aiservice.Repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final AiActivityService aiactivityService;
    private final RecommendationRepository recommendationRepository;


// jo bhi data aayega vo activity m map ho jayega or userId print hogi

    @KafkaListener(topics="${kafka.topic.name}", groupId = "activity-events-group")
    public void processActivity(Activity activity){

        log.info("Receive Activity for processing: {}" ,activity.getUserId());

        recommendation  Recommendation =aiactivityService.generateRecommendation(activity);
        recommendationRepository.save(Recommendation);
    }
}

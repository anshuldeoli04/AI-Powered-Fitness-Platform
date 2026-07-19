package com.example.aiservice.Service;

import com.example.aiservice.Entity.Activity;
import com.example.aiservice.Entity.recommendation;
import lombok.AllArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
//import tools.jackson.databind.JsonNode;
//import tools.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;


@Service
@Slf4j
@AllArgsConstructor

public class AiActivityService {

     private final GeminiService geminiService; //Gemini ke through ai ko call krna h


    public recommendation generateRecommendation(Activity activity){
        String prompt = createPromptForActivity(activity);
        String aiResponse =geminiService.getRecommendation(prompt);
        log.info("Response From AI {} " ,aiResponse);

        return processAiResponse(activity, aiResponse);

    }

    private recommendation processAiResponse(Activity activity, String aiResponse) {
        try{
            //ObjectMapper is inbuild class for work with JSON in Java
            //ye hamne thoda data clean krne ke liye kiya h user ko acha response show krane ke liye
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(aiResponse); //AI response ko ek JSON tree m convert krega
            JsonNode textNode = rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .get("parts")
                    .get(0)
                    .path("text");
            String jsonContent = textNode.asText()
                    .replaceAll("```json\\n","")
                    .replaceAll("\\n```", "")
                    .trim();

            //log.info("Clean AI Response {} " ,jsonContent);


            //Extract data for storing into Database
            JsonNode analysisJson = mapper.readTree(jsonContent);
            JsonNode analysisNode = analysisJson.path("analysis");
            //Analysis ko Json format se human Readable format m convert krenge
            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis, analysisNode, "overall", "Overall: ");
            addAnalysisSection(fullAnalysis, analysisNode, "performance", "Performance: ");
            addAnalysisSection(fullAnalysis, analysisNode, "pace", "Pace: ");
            addAnalysisSection(fullAnalysis, analysisNode, "heartRate", "Heart Rate: ");
            addAnalysisSection(fullAnalysis, analysisNode, "caloriesBurned", "Calories Burned: ");

            //Create List for improvement, suggestions, safety

            List<String> improvements = extractImprovements(analysisJson.path("improvements"));
            List<String> nextWorkout = extractNextWorkoutSuggestion(analysisJson.path("nextWorkoutSuggestion"));
            List<String> safety = extractSafety(analysisJson.path("safety"));
            List<String> recovery = extractRecovery(analysisJson.path("recovery"));
            String fitnessScore = extractFitnessScore(analysisJson.path("fitnessScore"));
            String riskAssessment = extractRiskAssessment(analysisJson.path("riskAssessment"));


            //Create Recommendation Object jo ki ham return krenge

            return recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .type(activity.getType().toString())
                    .improvements(improvements)
                    .nextWorkoutSuggestion(nextWorkout)
                    .safety(safety)
                    .recovery(recovery)
                    .fitnessScore(fitnessScore)
                    .riskAssessment(riskAssessment)
                    .createdAt(LocalDateTime.now())
                    .build();

        }catch (Exception e){
            log.error("Error while processing AI response", e);
            throw new RuntimeException("Failed to process AI response", e);
        }

    }

    private List<String> extractSafety(JsonNode safetyNode) {

        List<String> safety = new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item-> safety.add(item.asText()));
        }
        return safety.isEmpty() ?
                Collections.singletonList("follow general safety guidelines"):
                safety;

    }

    private List<String> extractNextWorkoutSuggestion(JsonNode node){

        List<String> suggestions = new ArrayList<>();

        if(node != null && !node.isMissingNode()){

            suggestions.add("Focus: " +
                    node.path("focus").asText());

            suggestions.add("Target Duration: " +
                    node.path("targetDuration").asText());

            suggestions.add("Target Calories: " +
                    node.path("targetCalories").asText());

            suggestions.add("Recommendation: " +
                    node.path("recommendation").asText());
        }

        return suggestions.isEmpty()
                ? Collections.singletonList("No next workout suggestion provided.")
                : suggestions;
    }

    private String extractRiskAssessment(JsonNode node){

        if(node == null || node.isMissingNode()){
            return "Risk Assessment Not Available";
        }

        return String.format("""
                        Risk : %s
                        
                        Reason :
                        %s
                        """,
                node.path("injuryRisk").asText(),
                node.path("reason").asText());
    }


    private String extractFitnessScore(JsonNode node){

        if(node == null || node.isMissingNode()){
            return "Fitness Score Not Available";
        }

        return String.format("""
                        Overall : %s
                        Strength : %s
                        Endurance : %s
                        Recovery : %s
                        """,
                node.path("overall").asText(),
                node.path("strength").asText(),
                node.path("endurance").asText(),
                node.path("recovery").asText());
    }



    private List<String> extractRecovery(JsonNode node){

        List<String> recovery = new ArrayList<>();

        if(node != null && !node.isMissingNode()){

            recovery.add("Sleep: " +
                    node.path("sleep").asText());

            recovery.add("Hydration: " +
                    node.path("hydration").asText());

            recovery.add("Nutrition: " +
                    node.path("nutrition").asText());
        }

        return recovery.isEmpty()
                ? Collections.singletonList("No recovery recommendation provided.")
                : recovery;
    }


    private List<String> extractImprovements(JsonNode improvementsNode) {

        List<String> improvements = new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(improvement->{
                String area= improvement.path("area").asText();
                String details= improvement.path("recommendation").asText();
                improvements.add(String.format("%s: %s", area, details));
            });
        }
        return improvements.isEmpty() ?
                Collections.singletonList("No specific improvements provided"):
                improvements;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {

        JsonNode value = analysisNode.path(key);

        if(!value.isMissingNode() && !value.isNull()){
            fullAnalysis.append(prefix)
                    .append(value.asText())
                    .append("\n\n");
        }

    }

    private String formatMetrics(Map<String, Object> metrics) {
        if (metrics == null || metrics.isEmpty()) {
            return "No additional metrics provided.";
        }

        StringBuilder sb = new StringBuilder();

        metrics.forEach((key, value) ->
                sb.append("- ")
                        .append(key)
                        .append(": ")
                        .append(value)
                        .append("\n"));

        return sb.toString().trim();

    }

//    private String createPromptForActivity(Activity activity) {
//        return String.format("""
//                Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
//                {
//                   "analysis": {
//                       "overall": "Overall analysis here",
//                       "pace": "Pace analysis here",
//                       "heartRate": "Heart rate analysis here",
//                       "caloriesBurned": "Calories analysis here"
//                   },
//                   "improvements": [
//                      {
//                          "area": "Area name",
//                          "recommendation": "Detailed recommendation"
//                      }
//                   ],
//                    "safety": [
//                        "safety point 1",
//                        "safety point 2",
//                    ]
//                }
//
//                Analyze this activity:
//                Activity Type: %s
//                Duration: %d minutes
//                Calories Burned: %d
//                Additional Metrics: %s
//
//                Provide detailed analysis focusing on performance, improvements, next workout suggestion, and safety guidelines.
//                Ensure the response follows the EXACT JSON format shown above.
//
//
//
//                """,
//                          activity.getType(),
//                          activity.getDuration(),
//                          activity.getCaloriesBurned(),
//                          activity.getAdditionalMatrix()
//                );
//
//
//    }
private String createPromptForActivity(Activity activity) {

    String activityType = activity.getType() != null
            ? activity.getType().toString()
            : "General Workout";

    Integer duration = activity.getDuration() != null
            ? activity.getDuration()
            : 0;

    Integer caloriesBurned = activity.getCaloriesBurned() != null
            ? activity.getCaloriesBurned()
            : 0;

    String metrics = formatMetrics(activity.getAdditionalMatrix());

    return String.format("""
        You are an expert Fitness Coach, Sports Scientist, and Performance Analyst.

        Analyze the workout activity data and generate a detailed fitness report.

        ACTIVITY DETAILS:
        - Activity Type: %s
        - Duration: %d minutes
        - Calories Burned: %d kcal

        Additional Metrics:
        %s

        IMPORTANT RULES:
        1. Return ONLY valid JSON.
        2. Do NOT use markdown code blocks.
        3. Do NOT add explanations before or after the JSON.
        4. All fields are mandatory.
        5. Use professional and personalized recommendations.
        6. If heart rate data is unavailable, clearly mention it.
        7. Generate exactly 4 improvement recommendations.
        8. Generate exactly 6 safety recommendations.
        9. Base all insights on the provided activity data.
        10. Keep responses concise but meaningful.

        JSON SCHEMA:

        {
          "analysis": {
            "overall": "Overall workout summary",
            "performance": "Performance evaluation",
            "pace": "Pace analysis",
            "heartRate": "Heart rate analysis",
            "caloriesBurned": "Calorie expenditure analysis"
          },

          "improvements": [
            {
              "area": "Area of improvement",
              "recommendation": "Detailed actionable recommendation"
            }
          ],

          "nextWorkoutSuggestion": {
            "focus": "Recommended workout focus",
            "targetDuration": "Suggested duration",
            "targetCalories": "Suggested calorie target",
            "recommendation": "Detailed next workout guidance"
          },

          "recovery": {
            "sleep": "Sleep recommendation",
            "hydration": "Hydration recommendation",
            "nutrition": "Nutrition recommendation"
          },

          "fitnessScore": {
            "overall": 0,
            "strength": 0,
            "endurance": 0,
            "recovery": 0
          },

          "riskAssessment": {
            "injuryRisk": "Low/Medium/High",
            "reason": "Reason for risk level"
          },

          "safety": [
            "Safety recommendation 1",
            "Safety recommendation 2",
            "Safety recommendation 3",
            "Safety recommendation 4",
            "Safety recommendation 5",
            "Safety recommendation 6"
          ]
        }

        Return ONLY the JSON object.
        """,
            activityType,
            duration,
            caloriesBurned,
            metrics
    );

}
}

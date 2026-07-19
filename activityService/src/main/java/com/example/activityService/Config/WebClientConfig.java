package com.example.activityService.Config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    //interservice ke liye important h
    @LoadBalanced
    public WebClient.Builder webClientBuilder(){

        return WebClient.builder();

    }

    @Bean
    public WebClient userServiceWebClient(WebClient.Builder webClientBuilder){
        return webClientBuilder
                .baseUrl("http://USER-SERVICE")
                .build();
    }

//    @Bean
//    public WebClient userServiceWebClient() {
//        return WebClient.builder()
//                .baseUrl("http://localhost:8081")
//                .build();
//    }
}

package com.example.activityService.Config;


import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.core.env.Environment;

@Configuration
@EnableMongoAuditing
public class MongoConfig {

    // Create MongoClient using properties from the Environment to avoid early @Value placeholder resolution issues
    @Bean
    public MongoClient mongoClient(Environment env) {
        String mongoUri = env.getProperty("spring.data.mongodb.uri", "mongodb://localhost:27017");
        return MongoClients.create(mongoUri);
    }

    @Bean
    public SimpleMongoClientDatabaseFactory mongoDbFactory(MongoClient mongoClient, Environment env) {
        String mongoDatabase = env.getProperty("spring.data.mongodb.database", "test");
        // explicitly create factory with the database name
        return new SimpleMongoClientDatabaseFactory(mongoClient, mongoDatabase);
    }

    @Bean
    public MongoTemplate mongoTemplate(SimpleMongoClientDatabaseFactory mongoDbFactory) {
        return new MongoTemplate(mongoDbFactory);
    }
}

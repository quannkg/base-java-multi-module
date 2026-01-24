package com.example.basemongo.config;

import com.example.basemongo.service.MongoSequenceService;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;

@AutoConfiguration
@EnableMongoAuditing
@EnableConfigurationProperties(MongoProperties.class)
public class MongoAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MongoClient mongoClient(MongoProperties properties) {
        ConnectionString connectionString = new ConnectionString(properties.getUri());
        MongoClientSettings settings = MongoClientSettings.builder()
            .applyConnectionString(connectionString)
            .retryWrites(true)
            .build();
        return MongoClients.create(settings);
    }

    @Bean
    @ConditionalOnMissingBean
    public MongoTemplate mongoTemplate(MongoClient mongoClient, MongoProperties properties) {
        return new MongoTemplate(mongoClient, properties.getDatabase());
    }

    @Bean
    @ConditionalOnMissingBean
    public MongoSequenceService mongoSequenceService(MongoTemplate template) {
        return new MongoSequenceService(template);
    }

    @Bean
    @ConditionalOnMissingBean
    public AuditorAware<String> auditorAware() {
        return () -> java.util.Optional.of("system"); // integrate with security later
    }
}

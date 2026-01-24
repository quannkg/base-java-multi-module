package com.example.baseminio.config;

import com.example.baseminio.service.MinioPresignedUrlService;
import com.example.baseminio.service.MinioTemplate;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(MinioProperties.class)
public class MinioAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MinioClient minioClient(MinioProperties properties) {
        MinioClient.Builder builder = MinioClient.builder()
            .endpoint(properties.getEndpoint())
            .credentials(properties.getAccessKey(), properties.getSecretKey());

        if (properties.getRegion() != null && !properties.getRegion().isBlank()) {
            builder.region(properties.getRegion());
        }

        return builder.build();
    }

    @Bean
    @ConditionalOnMissingBean
    public MinioTemplate minioTemplate(MinioClient client, MinioProperties properties) {
        MinioTemplate template = new MinioTemplate(client, properties);
        if (properties.isCreateBucket()) {
            template.ensureBucket(properties.getBucket());
        }
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public MinioPresignedUrlService minioPresignedUrlService(MinioClient client, MinioProperties properties) {
        return new MinioPresignedUrlService(client, properties);
    }
}

package com.example.baseredis.config;

import com.example.baseredis.service.RedisJsonService;
import com.example.baseredis.service.RedisLockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.baseredis.service.RedisPubSubService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@AutoConfiguration
@EnableConfigurationProperties(RedisProperties.class)
public class RedisAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LettuceConnectionFactory redisConnectionFactory(RedisProperties properties) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(properties.getHost(), properties.getPort());
        config.setDatabase(properties.getDatabase());
        if (properties.getPassword() != null && !properties.getPassword().isBlank()) {
            config.setPassword(RedisPassword.of(properties.getPassword()));
        }

        LettuceClientConfiguration.LettuceClientConfigurationBuilder builder = LettuceClientConfiguration.builder();
        if (properties.isSslEnabled()) {
            builder.useSsl();
        }
        return new LettuceConnectionFactory(config, builder.build());
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisTemplate<String, Object> redisTemplate(LettuceConnectionFactory factory, ObjectMapper objectMapper) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer(objectMapper));
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    @ConditionalOnMissingBean
    public StringRedisTemplate stringRedisTemplate(LettuceConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisMessageListenerContainer redisMessageListenerContainer(LettuceConnectionFactory factory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        return container;
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisJsonService redisJsonService(RedisTemplate<String, Object> redisTemplate, ObjectMapper mapper) {
        return new RedisJsonService(redisTemplate, mapper);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.redis.lock", name = "enabled", havingValue = "true", matchIfMissing = false)
    public RedisLockService redisLockService(StringRedisTemplate stringRedisTemplate) {
        return new RedisLockService(stringRedisTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.redis.pubsub", name = "enabled", havingValue = "true")
    public RedisPubSubService redisPubSubService(StringRedisTemplate stringRedisTemplate,
                                                 RedisMessageListenerContainer listenerContainer,
                                                 ObjectMapper objectMapper) {
        return new RedisPubSubService(stringRedisTemplate, listenerContainer, objectMapper);
    }
}

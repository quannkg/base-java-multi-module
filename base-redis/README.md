# base-redis

Shared Redis auto-configuration and helper services.

## Features
- `RedisAutoConfiguration` exposes `LettuceConnectionFactory`, `RedisTemplate`, and `StringRedisTemplate` using `app.redis.*` properties.
- `RedisJsonService` offers simple JSON-oriented `set/get/delete` helpers with optional TTL.
- `RedisLockService` (behind `app.redis.lock.enabled=true`) provides a lightweight mutex implementation.
- `RedisPubSubService` (enable with `app.redis.pubsub.enabled=true`) exposes `publish` / `subscribe` helpers, ideal
  for propagating notifications to WebSocket nodes or background workers.

## Usage
1. Add dependency `com.example:base-redis` in modules that need Redis.
2. Configure properties:
   ```properties
   app.redis.host=localhost
   app.redis.port=6379
   app.redis.database=0
app.redis.lock.enabled=true
app.redis.pubsub.enabled=true
   ```
3. Inject `RedisJsonService` or `RedisLockService` where needed.

Example:
```java
@Service
public class CachedConfigService {
    private final RedisJsonService redisJsonService;

    public CachedConfigService(RedisJsonService redisJsonService) {
        this.redisJsonService = redisJsonService;
    }

    public void cacheConfig(String id, ConfigView dto) {
        redisJsonService.setJson("config:" + id, dto, Duration.ofMinutes(10));
    }
}

// Pub/Sub
@Component
@ConditionalOnProperty(prefix = "app.redis.pubsub", name = "enabled", havingValue = "true")
class WsNotificationBridge {
    WsNotificationBridge(RedisPubSubService pubSubService, SimpMessagingTemplate messagingTemplate) {
        pubSubService.subscribe("ws:notify", NotificationPayload.class,
            payload -> messagingTemplate.convertAndSend("/topic/notify/" + payload.userId(), payload));
    }
}
```

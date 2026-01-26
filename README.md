# Prompt Base - Multi-Module Spring Boot Skeleton

Modules
- **base-model**: shared domain entities, enums, DTOs, Flyway migrations, constants, and blog/follow/profile schema.
- **base-security**: reusable JWT, authentication, authorization components.
- **base-admin**: Spring Boot admin API for managing users, groups, permissions, menus.
- **base-client**: Spring Boot client API for authentication, user profile, blog CRUD, media, interaction, notifications.
- **base-ws**: WebSocket/STOMP application for notifications (subscribes to Redis pub/sub).
- **base-redis**, **base-rabbit**, **base-minio**, **base-mongo**, **base-elastic**: infrastructure adapters (cache/pubsub locks, Rabbit events, MinIO storage, Mongo archive, Elasticsearch search).

All modules target Java 17 and inherit from the Maven parent `pom.xml`.

## Configuration Cheat Sheet

Every runnable app (`base-admin`, `base-client`, `base-ws`) reads the following properties (sample values shown in `base-client/src/main/resources/application.properties`):

```properties
server.port=8082
spring.datasource.url=jdbc:mysql://localhost:3306/base_platform
spring.datasource.username=root
spring.datasource.password=Admin@123
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true

app.security.jwt.access-token-ttl=PT15M
app.security.jwt.refresh-token-ttl=P7D
app.security.jwt.secret=ChangeMeToASharedSecureJwtSecret

# Redis cache + pub/sub
app.redis.host=localhost
app.redis.port=6379
app.redis.pubsub.enabled=true
app.blog.cache-prefix=blog:cache
app.blog.cache-ttl-seconds=60
app.blog.event-channel=blog.events

# MinIO media
app.minio.endpoint=http://localhost:9000
app.minio.access-key=minioadmin
app.minio.secret-key=minioadmin
app.minio.bucket=app-bucket
app.minio.create-bucket=true
app.blog.media-prefix=blogs

# Mongo archive
app.mongo.uri=mongodb://localhost:27017
app.mongo.database=prompt_base

# Elasticsearch
app.elastic.uris=http://localhost:9200
app.elastic.blog-index=blogs_search
```

Infrastructure can be spun up via `docker-compose.local.yml` (MySQL, Redis, RabbitMQ, MinIO, Mongo, Elasticsearch, Kafka, ...).

## Sample Flows

1. **Author publishes blog post**
   1. `POST /blogs` (base-client) with title/slug/content/media list.
   2. `POST /blogs/{id}/versions` with `{ "publish": true }` to publish.
   3. Flow:  
      - Persist JPA entities + cache invalidation.  
      - Archive version to Mongo (`blog_versions_archive`).  
      - Index document into Elasticsearch (`app.elastic.blog-index`).  
      - Publish Redis event `type=PUBLISH` to `app.blog.event-channel`; WebSocket layer broadcasts to followers.  
      - Persist notifications for followers (MySQL) and push via `/notifications`.

2. **User uploads media to library**
   1. Call `POST /blogs/media/presign` or upcoming `/media/library/presign` (MinIO) with filename/content type.  
   2. Receive `uploadUrl` + `objectKey` and perform HTTP PUT to MinIO.  
   3. Persist metadata via `POST /media/library/confirm` (base-client) to save into `user_media_library` along with the object key.  
   4. When author composes blog, they reference existing `objectKey` to embed images.

3. **Follower like/comment notifications**
   1. User hits `POST /blogs/{id}/likes/toggle` or `/comments`.  
   2. Service updates MySQL counts, invalidates Redis cache, emits `LIKE`/`COMMENT` events via Redis pub/sub.  
   3. base-ws subscribes to Redis channel and forwards to `/topic/blog/{id}`; clients listening to that topic receive real-time updates.

See controller/service classes in `base-client` for detailed request payloads. Use Swagger (`/swagger-ui/index.html`) on each module for live API documentation.

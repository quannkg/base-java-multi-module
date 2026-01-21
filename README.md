# Prompt Base - Multi-Module Spring Boot Skeleton

Modules
- **base-model**: shared domain entities, enums, DTOs, Flyway migrations, constants.
- **base-security**: reusable JWT, authentication, authorization components.
- **base-admin**: Spring Boot admin API for managing users, groups, permissions, menus.
- **base-client**: Spring Boot client API for authentication, profile, and business modules such as Asset.
- **base-ws**: WebSocket/STOMP application for notifications.
- **base-redis**, **base-rabbit**, **base-minio**: placeholders to keep space for future infrastructure adapters.

All modules target Java 17 and inherit from the Maven parent `pom.xml`.


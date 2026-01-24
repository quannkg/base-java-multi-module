# base-rabbit

RabbitMQ starter containing boilerplate exchange/queue declarations plus publisher/listener helpers.

## Highlights
- Auto-configures a topic exchange, durable queue, and binding using `app.rabbit.*` properties.
- Exposes a ready-to-use `RabbitTemplate` with Jackson converter.
- Provides `EventPublisher` for consistent JSON publishing (now supports custom headers & correlation ids).
- Ships with an optional `NotificationPublisher`/`NotificationLoggingListener` pair behind `app.rabbit.notification.*`
  for quickly wiring user-notification fanout flows.
- Includes an optional `LoggingEventListener` (enable with `app.rabbit.listener-enabled=true`) that demonstrates consuming arbitrary events.

## Properties
```properties
app.rabbit.exchange=app.exchange
app.rabbit.queue=app.notifications.q
app.rabbit.routing-key=app.notifications
app.rabbit.declare=true
app.rabbit.listener-enabled=false
app.rabbit.notification.enabled=true
app.rabbit.notification.log-receiver=true
```

## Example
```java
@Service
public class OutboxRelay {
    private final EventPublisher eventPublisher;

    public OutboxRelay(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void relay(OrderEvent event) {
        eventPublisher.publish(event, Map.of("x-event-type", "order.changed"));
    }
}

@RestController
@RequestMapping("/admin/notifications")
@ConditionalOnProperty(prefix = "app.rabbit.notification", name = "enabled", havingValue = "true")
class NotificationController {
    private final NotificationPublisher notificationPublisher;

    NotificationController(NotificationPublisher notificationPublisher) {
        this.notificationPublisher = notificationPublisher;
    }

    @PostMapping("/{userId}")
    public void notify(@PathVariable Long userId, @RequestBody NotificationRequest request) {
        notificationPublisher.sendUserNotification(userId, request.title(), request.body());
    }
}
```

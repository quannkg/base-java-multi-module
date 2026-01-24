# base-mongo

Reusable MongoDB starter with sensible defaults (auditing, sequence generator, base repositories).

## Features
- `MongoProperties`: host/port/URI switch plus automatic database name binding.
- `MongoAutoConfiguration`: configures `MongoTemplate`, enables auditing via `@EnableMongoAuditing`, and exposes a tiny `MongoSequenceService` for numeric ids.
- `BaseMongoEntity`: abstract class with `id`, `createdAt`, `updatedAt`, `createdBy`, `updatedBy`.
- `BaseMongoRepository`: interface that extends `MongoRepository` and `QuerydslPredicateExecutor` with additional helpers.
- `MongoPaginationHelper`: converts your pageable/filter request into `Aggregation` objects for listing screens.

## Properties
```properties
app.mongo.uri=mongodb://root:secret@localhost:27017
app.mongo.database=prompt_base
app.mongo.replica-set=rs0
```

## Example
```java
@Document(collection = "audit_events")
public class AuditEventDoc extends BaseMongoEntity {
    private String action;
    private Map<String, Object> details;
}

public interface AuditEventRepository extends BaseMongoRepository<AuditEventDoc, String> {}

@Service
public class AuditEventService {
    private final AuditEventRepository repo;
    private final MongoSequenceService sequenceService;

    public AuditEventService(AuditEventRepository repo, MongoSequenceService sequenceService) {
        this.repo = repo;
        this.sequenceService = sequenceService;
    }

    public AuditEventDoc create(AuditEventDoc doc) {
        doc.setId(sequenceService.nextId("audit_events"));
        return repo.save(doc);
    }
}
```

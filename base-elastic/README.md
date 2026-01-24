# base-elastic

Starter module that encapsulates Elasticsearch connectivity and a couple of opinionated helpers.

## Features
- `ElasticProperties` captures hosts, credentials, SSL, and default index naming.
- `ElasticAutoConfiguration` bootstraps `RestClient`, `ElasticsearchOperations`, and registers a reusable `ElasticIndexService`.
- `ElasticIndexService` wraps common admin operations (create/update mappings, bulk indexing, search with pageable request).
- `ElasticQueryBuilder` exposes helper methods to build term/match/range queries without coupling to app modules.

## Properties
```properties
app.elastic.uris=http://localhost:9200
app.elastic.username=elastic
app.elastic.password=changeme
app.elastic.enable-ssl=false
app.elastic.connect-timeout-ms=1000
app.elastic.socket-timeout-ms=30000
app.elastic.default-index=assets
```

## Example usage
```java
@Service
public class AuditSearchService {
    private final ElasticIndexService indexService;

    public AuditSearchService(ElasticIndexService indexService) {
        this.indexService = indexService;
    }

    public Page<AuditLog> search(AuditSearchRequest req) {
        Query query = ElasticQueryBuilder.bool()
            .must(ElasticQueryBuilder.term("actorId", req.actorId()))
            .filter(ElasticQueryBuilder.range("createdAt").gte(req.from()).lte(req.to()))
            .build(req.pageable());
        return indexService.search("audit_logs", query, AuditLog.class);
    }
}
```

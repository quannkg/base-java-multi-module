package com.example.baseelastic.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.elasticsearch.indices.PutMappingRequest;
import com.example.baseelastic.config.ElasticProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

public class ElasticIndexService {

    private static final Logger log = LoggerFactory.getLogger(ElasticIndexService.class);

    private final ElasticsearchClient client;
    private final ElasticProperties properties;
    private final ObjectMapper objectMapper;

    public ElasticIndexService(ElasticsearchClient client, ElasticProperties properties, ObjectMapper objectMapper) {
        this.client = client;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public boolean indexExists(String index) {
        try {
            return client.indices().exists(ExistsRequest.of(req -> req.index(index))).value();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to check index " + index, e);
        }
    }

    public void createIndex(String index, Map<String, Property> mappings, Map<String, Object> settings) {
        try {
            CreateIndexRequest request = CreateIndexRequest.of(builder -> builder
                .index(index)
                .mappings(mappings != null ? mappingsBuilder -> mappingsBuilder.properties(mappings) : null)
                .settings(settingsBuilder -> settings != null ? settingsBuilder.withJson(objectMapper.valueToTree(settings).traverse()) : settingsBuilder));
            client.indices().create(request);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create index " + index, e);
        }
    }

    public void putMapping(String index, Map<String, Property> mappings) {
        try {
            PutMappingRequest request = PutMappingRequest.of(builder -> builder.index(index).properties(mappings));
            client.indices().putMapping(request);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to update mapping for " + index, e);
        }
    }

    public <T> IndexResponse indexDocument(String index, String id, T document) {
        try {
            IndexRequest<T> request = IndexRequest.of(builder -> builder
                .index(indexOrDefault(index))
                .id(id)
                .document(document));
            return client.index(request);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to index document " + id, e);
        }
    }

    public <T> BulkResponse bulkIndex(String index, List<T> documents, Function<T, String> idExtractor) {
        try {
            BulkRequest request = BulkRequest.of(builder -> builder.index(indexOrDefault(index))
                .operations(documents.stream()
                    .map(doc -> BulkOperation.of(op -> op.index(idx -> idx
                        .index(indexOrDefault(index))
                        .id(idExtractor != null ? idExtractor.apply(doc) : null)
                        .document(doc))))
                    .toList()));
            return client.bulk(request);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to bulk index " + documents.size() + " docs", e);
        }
    }

    public <T> Page<T> search(String index, Query query, Class<T> clazz, Pageable pageable) {
        try {
            SearchRequest request = SearchRequest.of(builder -> builder
                .index(indexOrDefault(index))
                .query(query)
                .from((int) pageable.getOffset())
                .size(pageable.getPageSize()));
            SearchResponse<T> response = client.search(request, clazz);
            List<T> content = response.hits().hits().stream()
                .map(hit -> hit.source())
                .toList();
            return new PageImpl<>(content, pageable, response.hits().total() != null ? response.hits().total().value() : content.size());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to search index " + index, e);
        }
    }

    private String indexOrDefault(String index) {
        return (index == null || index.isBlank()) ? properties.getDefaultIndex() : index;
    }
}

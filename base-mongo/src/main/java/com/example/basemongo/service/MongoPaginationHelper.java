package com.example.basemongo.service;

import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationOptions;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

public class MongoPaginationHelper {

    private final MongoTemplate template;

    public MongoPaginationHelper(MongoTemplate template) {
        this.template = template;
    }

    public <T> Page<T> aggregate(String collection, List<AggregationOperation> operations,
                                 Pageable pageable, Class<T> clazz) {
        List<AggregationOperation> pipeline = new ArrayList<>(operations);
        pipeline.add(Aggregation.skip(pageable.getOffset()));
        pipeline.add(Aggregation.limit(pageable.getPageSize()));
        Aggregation aggregation = Aggregation.newAggregation(pipeline)
            .withOptions(AggregationOptions.builder().allowDiskUse(true).build());
        AggregationResults<T> results = template.aggregate(aggregation, collection, clazz);

        Aggregation countAggregation = Aggregation.newAggregation(operations)
            .withOptions(AggregationOptions.builder().allowDiskUse(true).build());
        long total = template.aggregate(countAggregation, collection, Document.class)
            .getMappedResults()
            .size();
        return new PageImpl<>(results.getMappedResults(), pageable, total);
    }
}

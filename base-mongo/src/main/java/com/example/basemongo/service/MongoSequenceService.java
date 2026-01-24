package com.example.basemongo.service;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.FindAndModifyOptions;

public class MongoSequenceService {

    private final MongoTemplate mongoTemplate;

    public MongoSequenceService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public String nextId(String sequenceName) {
        return String.valueOf(nextLong(sequenceName));
    }

    public long nextLong(String sequenceName) {
        Sequence counter = mongoTemplate.findAndModify(
            Query.query(Criteria.where("_id").is(sequenceName)),
            new Update().inc("value", 1),
            FindAndModifyOptions.options().returnNew(true).upsert(true),
            Sequence.class,
            "_sequences");
        return counter.value;
    }

    static class Sequence {
        String id;
        long value;
    }
}

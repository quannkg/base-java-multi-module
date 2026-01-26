package com.example.baseelastic.query;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQueryField;
import co.elastic.clients.json.JsonData;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;

public final class ElasticQueryBuilder {

    private ElasticQueryBuilder() {
    }

    public static BoolBuilder bool() {
        return new BoolBuilder();
    }

    public static Query term(String field, Object value) {
        return Query.of(q -> q.term(t -> t.field(field).value(toFieldValue(value))));
    }

    public static Query terms(String field, Collection<?> values) {
        List<FieldValue> fieldValues = values.stream()
            .map(ElasticQueryBuilder::toFieldValue)
            .toList();
        return Query.of(q -> q.terms(t -> t.field(field)
            .terms(new TermsQueryField.Builder().value(fieldValues).build())));
    }

    public static RangeBuilder range(String field) {
        return new RangeBuilder(field);
    }

    public static List<SortOptions> sort(Pageable pageable) {
        return pageable.getSort().stream()
            .map(order -> SortOptions.of(opt -> opt.field(field -> field.field(order.getProperty())
                .order(order.isAscending()
                    ? SortOrder.Asc
                    : SortOrder.Desc))))
            .toList();
    }

    public static class BoolBuilder {
        private final BoolQuery.Builder delegate = new BoolQuery.Builder();

        public BoolBuilder must(Query query) {
            delegate.must(query);
            return this;
        }

        public BoolBuilder should(Query query) {
            delegate.should(query);
            return this;
        }

        public BoolBuilder filter(Query query) {
            delegate.filter(query);
            return this;
        }

        public BoolBuilder mustNot(Query query) {
            delegate.mustNot(query);
            return this;
        }

        public Query build() {
            return Query.of(q -> q.bool(delegate.build()));
        }
    }

    public static class RangeBuilder {
        private final RangeQuery.Builder builder;

        RangeBuilder(String field) {
            this.builder = new RangeQuery.Builder().field(field);
        }

        public RangeBuilder gte(Instant value) {
            builder.gte(JsonData.of(value.toString()));
            return this;
        }

        public RangeBuilder lte(Instant value) {
            builder.lte(JsonData.of(value.toString()));
            return this;
        }

        public RangeBuilder gt(Number value) {
            builder.gt(JsonData.of(value));
            return this;
        }

        public RangeBuilder lt(Number value) {
            builder.lt(JsonData.of(value));
            return this;
        }

        public Query build() {
            return Query.of(q -> q.range(builder.build()));
        }
    }

    private static FieldValue toFieldValue(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("Elasticsearch term value must not be null");
        }
        if (value instanceof Integer || value instanceof Long || value instanceof Short || value instanceof Byte) {
            return FieldValue.of(((Number) value).longValue());
        }
        if (value instanceof Float || value instanceof Double) {
            return FieldValue.of(((Number) value).doubleValue());
        }
        if (value instanceof Boolean bool) {
            return FieldValue.of(bool);
        }
        if (value instanceof String string) {
            return FieldValue.of(string);
        }
        return FieldValue.of(JsonData.of(value));
    }
}

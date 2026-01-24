package com.example.baseelastic.query;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQueryField;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class ElasticQueryBuilder {

    private ElasticQueryBuilder() {
    }

    public static BoolBuilder bool() {
        return new BoolBuilder();
    }

    public static Query term(String field, Object value) {
        return Query.of(q -> q.term(TermQuery.of(t -> t.field(field).value(value))));
    }

    public static Query terms(String field, Collection<?> values) {
        return Query.of(q -> q.terms(TermsQuery.of(t -> t.field(field)
            .terms(new TermsQueryField.Builder().value(values.stream().map(v -> builder -> builder.value(v)).toList()).build()))));
    }

    public static RangeBuilder range(String field) {
        return new RangeBuilder(field);
    }

    public static List<SortOptions> sort(Pageable pageable) {
        return pageable.getSort().stream()
            .map(order -> SortOptions.of(opt -> opt.field(field -> field.field(order.getProperty())
                .order(order.isAscending()
                    ? co.elastic.clients.elasticsearch._types.SortOrder.Asc
                    : co.elastic.clients.elasticsearch._types.SortOrder.Desc))))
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
            builder.gte(value.toString());
            return this;
        }

        public RangeBuilder lte(Instant value) {
            builder.lte(value.toString());
            return this;
        }

        public RangeBuilder gt(Number value) {
            builder.gt(value.toString());
            return this;
        }

        public RangeBuilder lt(Number value) {
            builder.lt(value.toString());
            return this;
        }

        public Query build() {
            return Query.of(q -> q.range(builder.build()));
        }
    }
}

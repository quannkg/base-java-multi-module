package com.example.baseclient.service;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.example.baseclient.dto.BlogSearchDocument;
import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.BlogVersion;
import com.example.basemodel.domain.enums.BlogStatus;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.service.BaseService;
import com.example.baseelastic.query.ElasticQueryBuilder;
import com.example.baseelastic.service.ElasticIndexService;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class BlogSearchService extends BaseService {

    private final ElasticIndexService elasticIndexService;

    @Value("${app.elastic.blog-index:blogs_search}")
    private String blogIndex;

    public BlogSearchService(ElasticIndexService elasticIndexService) {
        this.elasticIndexService = elasticIndexService;
    }

    public void index(Blog blog, BlogVersion version) {
        if (blog.getStatus() != BlogStatus.PUBLISHED) {
            return;
        }
        BlogSearchDocument document = BlogSearchDocument.builder()
            .id(blog.getId())
            .title(blog.getTitle())
            .summary(blog.getSummary())
            .content(version.getContent())
            .tags(blog.getTags().stream().map(tag -> tag.getSlug()).toList())
            .categories(blog.getCategories().stream().map(category -> category.getSlug()).toList())
            .authorName(blog.getAuthor() != null ? blog.getAuthor().getUsername() : null)
            .publishedAt(blog.getPublishedAt())
            .status(blog.getStatus().name())
            .build();
        elasticIndexService.indexDocument(blogIndex, blog.getId().toString(), document);
    }

    public void remove(Long blogId) {
        elasticIndexService.deleteDocument(blogIndex, blogId.toString());
    }

    public PageResponse<BlogSearchDocument> search(String keyword, Integer page, Integer size) {
        Pageable pageable = buildPageable(page, size, null, Sort.by(Sort.Direction.DESC, "publishedAt"));
        Query query = buildQuery(keyword);
        Page<BlogSearchDocument> results = elasticIndexService.search(blogIndex, query, BlogSearchDocument.class, pageable);
        return PageResponse.<BlogSearchDocument>builder()
            .items(results.getContent())
            .page(results.getNumber())
            .size(results.getSize())
            .totalElements(results.getTotalElements())
            .totalPages(results.getTotalPages())
            .build();
    }

    private Query buildQuery(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Query.of(q -> q.matchAll(ma -> ma));
        }
        return Query.of(q -> q.bool(b -> b
            .should(s -> s.match(m -> m.field("title").query(keyword)))
            .should(s -> s.match(m -> m.field("summary").query(keyword)))
            .should(s -> s.match(m -> m.field("content").query(keyword)))
            .minimumShouldMatch("1")));
    }
}

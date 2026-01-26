package com.example.basemongo.service;

import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.BlogVersion;
import com.example.basemongo.domain.blog.BlogVersionDocument;
import com.example.basemongo.repository.BlogVersionDocumentRepository;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class BlogVersionArchiveService {

    private final BlogVersionDocumentRepository repository;

    public BlogVersionArchiveService(BlogVersionDocumentRepository repository) {
        this.repository = repository;
    }

    public void archive(Blog blog, BlogVersion version) {
        BlogVersionDocument document = BlogVersionDocument.builder()
            .blogId(blog.getId())
            .versionNumber(version.getVersionNumber())
            .status(version.getStatus())
            .content(version.getContent())
            .authorId(blog.getAuthor() != null ? blog.getAuthor().getId() : null)
            .authorName(blog.getAuthor() != null ? blog.getAuthor().getUsername() : null)
            .title(blog.getTitle())
            .slug(blog.getSlug())
            .summary(blog.getSummary())
            .coverImage(blog.getCoverImage())
            .tags(blog.getTags().stream().map(tag -> tag.getSlug()).collect(Collectors.toList()))
            .categories(blog.getCategories().stream().map(category -> category.getSlug()).collect(Collectors.toList()))
            .createdAt(version.getCreatedAt())
            .blogPublishedAt(blog.getPublishedAt())
            .archivedAt(Instant.now())
            .build();
        repository.save(document);
    }

    public List<BlogVersionDocument> history(Long blogId) {
        return repository.findByBlogIdOrderByVersionNumberDesc(blogId);
    }
}

package com.example.baseclient.mapper;

import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.BlogCategory;
import com.example.basemodel.domain.entity.BlogMedia;
import com.example.basemodel.domain.entity.BlogTag;
import com.example.basemodel.domain.entity.BlogVersion;
import com.example.basemodel.dto.blog.BlogMediaResponse;
import com.example.basemodel.dto.blog.BlogResponse;
import com.example.basemodel.dto.blog.BlogVersionResponse;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class BlogMapper {

    public BlogResponse toResponse(Blog blog) {
        return toResponse(blog, Collections.emptyList(), Collections.emptyList());
    }

    public BlogResponse toResponse(Blog blog, List<BlogVersion> versions, List<BlogMedia> media) {
        return BlogResponse.builder()
            .id(blog.getId())
            .title(blog.getTitle())
            .slug(blog.getSlug())
            .summary(blog.getSummary())
            .status(blog.getStatus())
            .publishedAt(blog.getPublishedAt())
            .coverImageUrl(blog.getCoverImage())
            .tags(mapTags(blog.getTags()))
            .categories(mapCategories(blog.getCategories()))
            .likeCount(blog.getLikeCount())
            .commentCount(blog.getCommentCount())
            .viewCount(blog.getViewCount())
            .lastVersion(blog.getLastVersion())
            .createdAt(blog.getCreatedAt())
            .updatedAt(blog.getUpdatedAt())
            .versions(versions.stream().map(this::toVersionResponse).toList())
            .media(media.stream().map(this::toMediaResponse).toList())
            .build();
    }

    public BlogVersionResponse toVersionResponse(BlogVersion version) {
        return BlogVersionResponse.builder()
            .id(version.getId())
            .versionNumber(version.getVersionNumber())
            .status(version.getStatus())
            .content(version.getContent())
            .createdAt(version.getCreatedAt())
            .createdBy(version.getCreatedBy() != null ? version.getCreatedBy().getId() : null)
            .build();
    }

    public BlogMediaResponse toMediaResponse(BlogMedia media) {
        return BlogMediaResponse.builder()
            .id(media.getId())
            .mediaType(media.getMediaType())
            .objectKey(media.getObjectKey())
            .url(media.getUrl())
            .sortOrder(media.getSortOrder())
            .build();
    }

    private List<String> mapTags(Iterable<BlogTag> tags) {
        if (tags == null) {
            return List.of();
        }
        return iterableToStream(tags).map(BlogTag::getSlug).toList();
    }

    private List<String> mapCategories(Iterable<BlogCategory> categories) {
        if (categories == null) {
            return List.of();
        }
        return iterableToStream(categories).map(BlogCategory::getSlug).toList();
    }

    private <T> java.util.stream.Stream<T> iterableToStream(Iterable<T> iterable) {
        return iterable == null ? java.util.stream.Stream.empty()
            : ((iterable instanceof java.util.Collection<T> collection)
            ? collection.stream()
            : java.util.stream.StreamSupport.stream(iterable.spliterator(), false));
    }
}

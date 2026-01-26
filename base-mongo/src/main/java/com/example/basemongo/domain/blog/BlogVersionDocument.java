package com.example.basemongo.domain.blog;

import com.example.basemodel.domain.enums.BlogVersionStatus;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "blog_versions_archive")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlogVersionDocument {

    @Id
    private String id;
    private Long blogId;
    private Integer versionNumber;
    private BlogVersionStatus status;
    private String content;
    private Long authorId;
    private String authorName;
    private String title;
    private String slug;
    private String summary;
    private String coverImage;
    private List<String> tags;
    private List<String> categories;
    private Instant createdAt;
    private Instant blogPublishedAt;
    private Instant archivedAt;
}

package com.example.baseclient.dto;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BlogSearchDocument {
    Long id;
    String title;
    String summary;
    String content;
    List<String> tags;
    List<String> categories;
    String authorName;
    Instant publishedAt;
    String status;
}

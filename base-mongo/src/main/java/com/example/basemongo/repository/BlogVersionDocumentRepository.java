package com.example.basemongo.repository;

import com.example.basemongo.domain.blog.BlogVersionDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BlogVersionDocumentRepository extends MongoRepository<BlogVersionDocument, String> {
    List<BlogVersionDocument> findByBlogIdOrderByVersionNumberDesc(Long blogId);
}

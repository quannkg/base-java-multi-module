package com.example.baseclient.service;

import com.example.baseclient.mapper.BlogMapper;
import com.example.baseclient.service.impl.BlogInteractionServiceImpl;
import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.BlogComment;
import com.example.basemodel.domain.entity.BlogLike;
import com.example.basemodel.domain.entity.BlogLikeId;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.enums.BlogCommentStatus;
import com.example.basemodel.domain.enums.BlogStatus;
import com.example.basemodel.dto.blog.BlogCommentRequest;
import com.example.basemodel.dto.blog.BlogCommentResponse;
import com.example.basemodel.dto.blog.BlogCommentUpdateRequest;
import com.example.basemodel.dto.blog.BlogLikeResponse;
import com.example.basemodel.dto.blog.BlogRealtimeEvent;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.BlogCommentRepository;
import com.example.basemodel.repository.BlogLikeRepository;
import com.example.basemodel.repository.BlogRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import com.example.baseredis.service.RedisJsonService;
import com.example.baseredis.service.RedisPubSubService;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class BlogInteractionService extends BaseService implements BlogInteractionServiceImpl {

    private final BlogRepository blogRepository;
    private final BlogLikeRepository blogLikeRepository;
    private final BlogCommentRepository blogCommentRepository;
    private final UserRepository userRepository;
    private final BlogMapper blogMapper;
    private final Optional<RedisPubSubService> redisPubSubService;
    private final Optional<RedisJsonService> redisJsonService;
    @Value("${app.blog.event-channel:blog.events}")
    private String eventChannel;
    @Value("${app.blog.cache-prefix:blog:cache}")
    private String blogCachePrefix;

    public BlogInteractionService(BlogRepository blogRepository,
                                  BlogLikeRepository blogLikeRepository,
                                  BlogCommentRepository blogCommentRepository,
                                  UserRepository userRepository,
                                  BlogMapper blogMapper,
                                  Optional<RedisPubSubService> redisPubSubService,
                                  Optional<RedisJsonService> redisJsonService) {
        this.blogRepository = blogRepository;
        this.blogLikeRepository = blogLikeRepository;
        this.blogCommentRepository = blogCommentRepository;
        this.userRepository = userRepository;
        this.blogMapper = blogMapper;
        this.redisPubSubService = redisPubSubService;
        this.redisJsonService = redisJsonService;
    }

    @Override
    public BlogLikeResponse toggleLike(Long blogId) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        ensurePublished(blog);
        User user = loadCurrentUser();
        BlogLikeId id = new BlogLikeId(blogId, user.getId());
        boolean liked;
        if (blogLikeRepository.existsById(id)) {
            blogLikeRepository.deleteById(id);
            liked = false;
        } else {
            BlogLike like = BlogLike.builder()
                .id(id)
                .blog(blog)
                .user(user)
                .build();
            blogLikeRepository.save(like);
            liked = true;
            publishRealtimeEvent(BlogRealtimeEvent.builder()
                .type("LIKE")
                .blogId(blogId)
                .actorId(user.getId())
                .actorName(user.getUsername())
                .payload(blog.getTitle())
                .timestamp(Instant.now())
                .build());
        }
        long count = blogLikeRepository.countByBlogId(blogId);
        blog.setLikeCount((int) count);
        blogRepository.save(blog);
        evictBlogCache(blogId);
        return BlogLikeResponse.builder()
            .liked(liked)
            .likeCount(count)
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BlogCommentResponse> listComments(Long blogId, Integer page, Integer size) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        ensurePublished(blog);
        Pageable pageable = buildPageable(page, size, null, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<BlogComment> comments = blogCommentRepository.findByBlogIdAndParentIsNullOrderByCreatedAtDesc(blogId, pageable);
        List<BlogCommentResponse> responses = comments.stream()
            .map(comment -> toResponse(comment, 1))
            .collect(Collectors.toList());
        return PageResponse.<BlogCommentResponse>builder()
            .items(responses)
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(comments.getTotalElements())
            .totalPages(comments.getTotalPages())
            .build();
    }

    @Override
    public BlogCommentResponse createComment(Long blogId, BlogCommentRequest request) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        ensurePublished(blog);
        User user = loadCurrentUser();
        BlogComment parent = null;
        if (request.getParentId() != null) {
            parent = blogCommentRepository.findById(request.getParentId())
                .orElseThrow(() -> new NotFoundException("Parent comment not found"));
            if (!parent.getBlog().getId().equals(blogId)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "Parent comment mismatch");
            }
            ensureDepth(parent, 1);
        }
        BlogComment comment = BlogComment.builder()
            .blog(blog)
            .user(user)
            .parent(parent)
            .content(request.getContent())
            .status(BlogCommentStatus.ACTIVE)
            .build();
        blogCommentRepository.save(comment);
        int currentCount = blog.getCommentCount() != null ? blog.getCommentCount() : 0;
        blog.setCommentCount(currentCount + 1);
        blogRepository.save(blog);
        publishRealtimeEvent(BlogRealtimeEvent.builder()
            .type("COMMENT")
            .blogId(blogId)
            .actorId(user.getId())
            .actorName(user.getUsername())
            .payload(comment.getContent())
            .timestamp(Instant.now())
            .build());
        evictBlogCache(blogId);
        return toResponse(comment, parent == null ? 1 : calculateDepth(comment));
    }

    @Override
    public BlogCommentResponse updateComment(Long blogId, Long commentId, BlogCommentUpdateRequest request) {
        BlogComment comment = blogCommentRepository.findById(commentId)
            .orElseThrow(() -> new NotFoundException("Comment not found"));
        if (!comment.getBlog().getId().equals(blogId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Comment does not belong to blog");
        }
        ensureCommentOwnerOrAuthor(comment);
        comment.setContent(request.getContent());
        BlogComment saved = blogCommentRepository.save(comment);
        evictBlogCache(blogId);
        return toResponse(saved, calculateDepth(saved));
    }

    @Override
    public void deleteComment(Long blogId, Long commentId) {
        BlogComment comment = blogCommentRepository.findById(commentId)
            .orElseThrow(() -> new NotFoundException("Comment not found"));
        if (!comment.getBlog().getId().equals(blogId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Comment does not belong to blog");
        }
        ensureCommentOwnerOrAuthor(comment);
        comment.setStatus(BlogCommentStatus.DELETED);
        comment.setContent("[deleted]");
        blogCommentRepository.save(comment);
        evictBlogCache(blogId);
    }

    private BlogCommentResponse toResponse(BlogComment comment, int depth) {
        List<BlogCommentResponse> replies = List.of();
        if (depth < 3) {
            List<BlogComment> children = blogCommentRepository.findByParentIdOrderByCreatedAtAsc(comment.getId());
            replies = children.stream().map(child -> toResponse(child, depth + 1)).toList();
        }
        return BlogCommentResponse.builder()
            .id(comment.getId())
            .blogId(comment.getBlog().getId())
            .parentId(comment.getParent() != null ? comment.getParent().getId() : null)
            .userId(comment.getUser().getId())
            .username(comment.getUser().getUsername())
            .content(comment.getContent())
            .likeCount(comment.getLikeCount())
            .createdAt(comment.getCreatedAt())
            .updatedAt(comment.getUpdatedAt())
            .deleted(comment.getStatus() == BlogCommentStatus.DELETED)
            .replies(replies)
            .build();
    }

    private void ensurePublished(Blog blog) {
        if (blog.getStatus() != BlogStatus.PUBLISHED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Blog not published");
        }
    }

    private void ensureCommentOwnerOrAuthor(BlogComment comment) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        Long userId = current.getUserId();
        boolean isOwner = comment.getUser().getId().equals(userId);
        boolean isAuthor = comment.getBlog().getAuthor().getId().equals(userId);
        if (!isOwner && !isAuthor) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Not allowed");
        }
    }

    private void ensureDepth(BlogComment comment, int level) {
        if (level >= 3) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Maximum depth exceeded");
        }
        if (comment.getParent() != null) {
            ensureDepth(comment.getParent(), level + 1);
        }
    }

    private int calculateDepth(BlogComment comment) {
        int depth = 1;
        BlogComment current = comment;
        while (current.getParent() != null) {
            depth++;
            current = current.getParent();
        }
        return depth;
    }

    private User loadCurrentUser() {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return userRepository.findById(principal.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void publishRealtimeEvent(BlogRealtimeEvent event) {
        redisPubSubService.ifPresent(service -> service.publish(eventChannel, event));
    }

    private void evictBlogCache(Long blogId) {
        redisJsonService.ifPresent(service -> service.delete(blogCachePrefix + ":" + blogId));
    }
}

package com.example.baseclient.service;

import com.example.baseclient.mapper.BlogMapper;
import com.example.baseclient.service.impl.BlogServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.BlogCategory;
import com.example.basemodel.domain.entity.BlogMedia;
import com.example.basemodel.dto.blog.BlogRealtimeEvent;
import com.example.basemodel.domain.entity.BlogTag;
import com.example.basemodel.domain.entity.BlogVersion;
import com.example.basemodel.domain.entity.Notification;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.enums.BlogStatus;
import com.example.basemodel.domain.enums.BlogVersionStatus;
import com.example.basemodel.dto.blog.BlogCreateRequest;
import com.example.basemodel.dto.blog.BlogMediaRequest;
import com.example.basemodel.dto.blog.BlogMediaResponse;
import com.example.basemodel.dto.blog.BlogMediaUploadRequest;
import com.example.basemodel.dto.blog.BlogMediaUploadResponse;
import com.example.basemodel.dto.blog.BlogResponse;
import com.example.basemodel.dto.blog.BlogUpdateRequest;
import com.example.basemodel.dto.blog.BlogVersionRequest;
import com.example.basemodel.dto.blog.BlogVersionResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.BlogCategoryRepository;
import com.example.basemodel.repository.BlogMediaRepository;
import com.example.basemodel.repository.BlogRepository;
import com.example.basemodel.repository.BlogTagRepository;
import com.example.basemodel.repository.BlogVersionRepository;
import com.example.basemodel.repository.NotificationRepository;
import com.example.basemodel.repository.UserFollowAuthorRepository;
import com.example.basemodel.repository.UserFollowBlogRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import com.example.baseredis.service.RedisJsonService;
import com.example.baseredis.service.RedisPubSubService;
import com.example.baseminio.service.MinioPresignedUrlService;
import com.example.basemongo.service.BlogVersionArchiveService;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import java.net.URI;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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
public class BlogService extends BaseService implements BlogServiceImpl {

    private final BlogRepository blogRepository;
    private final BlogVersionRepository blogVersionRepository;
    private final BlogMediaRepository blogMediaRepository;
    private final BlogTagRepository blogTagRepository;
    private final BlogCategoryRepository blogCategoryRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final UserFollowAuthorRepository userFollowAuthorRepository;
    private final UserFollowBlogRepository userFollowBlogRepository;
    private final BlogMapper blogMapper;
    private final MinioPresignedUrlService presignedUrlService;
    private final Optional<RedisPubSubService> redisPubSubService;
    private final Optional<RedisJsonService> redisJsonService;
    private final Optional<BlogVersionArchiveService> blogVersionArchiveService;
    private final Optional<BlogSearchService> blogSearchService;

    @Value("${app.blog.media-prefix:blogs}")
    private String mediaPrefix;
    @Value("${app.blog.event-channel:blog.events}")
    private String eventChannel;
    @Value("${app.blog.cache-prefix:blog:cache}")
    private String blogCachePrefix;
    @Value("${app.blog.cache-ttl-seconds:60}")
    private long blogCacheTtlSeconds;

    public BlogService(BlogRepository blogRepository,
                       BlogVersionRepository blogVersionRepository,
                       BlogMediaRepository blogMediaRepository,
                       BlogTagRepository blogTagRepository,
                       BlogCategoryRepository blogCategoryRepository,
                       UserRepository userRepository,
                       NotificationRepository notificationRepository,
                       UserFollowAuthorRepository userFollowAuthorRepository,
                       UserFollowBlogRepository userFollowBlogRepository,
                       BlogMapper blogMapper,
                       MinioPresignedUrlService presignedUrlService,
                       Optional<RedisPubSubService> redisPubSubService,
                       Optional<RedisJsonService> redisJsonService,
                       Optional<BlogVersionArchiveService> blogVersionArchiveService,
                       Optional<BlogSearchService> blogSearchService) {
        this.blogRepository = blogRepository;
        this.blogVersionRepository = blogVersionRepository;
        this.blogMediaRepository = blogMediaRepository;
        this.blogTagRepository = blogTagRepository;
        this.blogCategoryRepository = blogCategoryRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.userFollowAuthorRepository = userFollowAuthorRepository;
        this.userFollowBlogRepository = userFollowBlogRepository;
        this.blogMapper = blogMapper;
        this.presignedUrlService = presignedUrlService;
        this.redisPubSubService = redisPubSubService;
        this.redisJsonService = redisJsonService;
        this.blogVersionArchiveService = blogVersionArchiveService;
        this.blogSearchService = blogSearchService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BlogResponse> search(String keyword, Integer page, Integer size, String sort) {
        Pageable pageable = buildPageable(page, size, sort, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Blog> blogs;
        if (StringUtils.hasText(keyword)) {
            blogs = blogRepository.findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            blogs = blogRepository.findAll(pageable);
        }
        return PageResponse.<BlogResponse>builder()
            .items(blogs.stream().map(blogMapper::toResponse).collect(Collectors.toList()))
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(blogs.getTotalElements())
            .totalPages(blogs.getTotalPages())
            .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BlogResponse get(Long id) {
        Optional<BlogResponse> cached = readBlogCache(id);
        if (cached.isPresent()) {
            return cached.get();
        }
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceReadPermission(blog);
        List<BlogVersion> versions = blogVersionRepository.findByBlogIdOrderByVersionNumberDesc(blog.getId());
        List<BlogMedia> media = blogMediaRepository.findByBlogId(blog.getId());
        BlogResponse response = blogMapper.toResponse(blog, versions, media);
        cacheBlogResponse(id, response);
        return response;
    }

    @Override
    public BlogResponse create(BlogCreateRequest request) {
        validateSlugUnique(request.getSlug(), null);
        User author = loadCurrentUser();
        Blog blog = Blog.builder()
            .author(author)
            .title(request.getTitle())
            .slug(slugify(request.getSlug()))
            .summary(request.getSummary())
            .status(BlogStatus.DRAFT)
            .coverImage(request.getCoverImageUrl())
            .build();
        blog.setTags(new HashSet<>(resolveTags(request.getTags())));
        blog.setCategories(new HashSet<>(resolveCategories(request.getCategories())));
        Blog savedBlog = blogRepository.save(blog);

        BlogVersion version = BlogVersion.builder()
            .blog(savedBlog)
            .versionNumber(1)
            .content(request.getContent())
            .status(BlogVersionStatus.DRAFT)
            .createdBy(author)
            .build();
        blogVersionRepository.save(version);
        blogVersionArchiveService.ifPresent(service -> service.archive(savedBlog, version));

        attachMediaList(savedBlog, author, request.getMedia());

        List<BlogMedia> media = blogMediaRepository.findByBlogId(savedBlog.getId());
        BlogResponse response = blogMapper.toResponse(savedBlog, List.of(version), media);
        cacheBlogResponse(savedBlog.getId(), response);
        return response;
    }

    @Override
    public BlogResponse update(Long id, BlogUpdateRequest request) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceWritePermission(blog);
        validateSlugUnique(request.getSlug(), blog.getId());
        blog.setTitle(request.getTitle());
        blog.setSlug(slugify(request.getSlug()));
        blog.setSummary(request.getSummary());
        blog.setCoverImage(request.getCoverImageUrl());
        blog.getTags().clear();
        blog.getTags().addAll(resolveTags(request.getTags()));
        blog.getCategories().clear();
        blog.getCategories().addAll(resolveCategories(request.getCategories()));
        Blog saved = blogRepository.save(blog);
        List<BlogVersion> versions = blogVersionRepository.findByBlogIdOrderByVersionNumberDesc(saved.getId());
        List<BlogMedia> media = blogMediaRepository.findByBlogId(saved.getId());
        BlogResponse response = blogMapper.toResponse(saved, versions, media);
        cacheBlogResponse(saved.getId(), response);
        return response;
    }

    @Override
    public void delete(Long id) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceWritePermission(blog);
        evictBlogCache(blog.getId());
        blogRepository.delete(blog);
        blogSearchService.ifPresent(service -> service.remove(id));
    }

    @Override
    public BlogVersionResponse createVersion(Long blogId, BlogVersionRequest request) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceWritePermission(blog);
        int nextVersion = blog.getLastVersion() + 1;
        User current = loadCurrentUser();
        BlogVersion version = BlogVersion.builder()
            .blog(blog)
            .versionNumber(nextVersion)
            .content(request.getContent())
            .status(request.isPublish() ? BlogVersionStatus.PUBLISHED : BlogVersionStatus.DRAFT)
            .createdBy(current)
            .build();
        blogVersionRepository.save(version);
        blogVersionArchiveService.ifPresent(service -> service.archive(blog, version));
        blog.setLastVersion(nextVersion);
        boolean becamePublished = false;
        if (request.isPublish()) {
            blog.setStatus(BlogStatus.PUBLISHED);
            blog.setPublishedAt(Instant.now());
            becamePublished = true;
        }
        blogRepository.save(blog);
        if (becamePublished) {
            notifyFollowersOnPublish(blog);
            blogSearchService.ifPresent(service -> service.index(blog, version));
        }
        evictBlogCache(blog.getId());
        return blogMapper.toVersionResponse(version);
    }

    @Override
    public BlogMediaResponse addMedia(Long blogId, BlogMediaRequest request) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceWritePermission(blog);
        User user = loadCurrentUser();
        BlogMedia media = BlogMedia.builder()
            .blog(blog)
            .owner(user)
            .mediaType(request.getMediaType())
            .objectKey(request.getObjectKey())
            .url(request.getUrl())
            .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
            .build();
        BlogMedia saved = blogMediaRepository.save(media);
        evictBlogCache(blogId);
        return blogMapper.toMediaResponse(saved);
    }

    @Override
    public void removeMedia(Long blogId, Long mediaId) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        enforceWritePermission(blog);
        BlogMedia media = blogMediaRepository.findById(mediaId).orElseThrow(() -> new NotFoundException("Media not found"));
        if (!media.getBlog().getId().equals(blog.getId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Media does not belong to blog");
        }
        blogMediaRepository.delete(media);
        evictBlogCache(blogId);
    }

    @Override
    public BlogMediaUploadResponse createUploadUrl(BlogMediaUploadRequest request) {
        User user = loadCurrentUser();
        String sanitizedName = sanitizeFileName(request.getFileName());
        String objectKey = "%s/%d/%s_%s".formatted(mediaPrefix, user.getId(), UUID.randomUUID(), sanitizedName);
        URI upload = presignedUrlService.createUploadUrl(null, objectKey, Duration.ofMinutes(10));
        URI download = presignedUrlService.createDownloadUrl(null, objectKey, Duration.ofHours(1));
        return BlogMediaUploadResponse.builder()
            .objectKey(objectKey)
            .uploadUrl(upload.toString())
            .downloadUrl(download.toString())
            .build();
    }

    private void validateSlugUnique(String slug, Long id) {
        String normalized = slugify(slug);
        boolean exists = id == null
            ? blogRepository.existsBySlug(normalized)
            : blogRepository.existsBySlugAndIdNot(normalized, id);
        if (exists) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Slug already exists");
        }
    }

    private Set<BlogTag> resolveTags(List<String> tags) {
        if (tags == null) {
            return Set.of();
        }
        return tags.stream()
            .filter(StringUtils::hasText)
            .map(this::resolveTag)
            .collect(Collectors.toSet());
    }

    private BlogTag resolveTag(String raw) {
        String slug = slugify(raw);
        return blogTagRepository.findBySlug(slug)
            .orElseGet(() -> blogTagRepository.save(BlogTag.builder()
                .name(raw)
                .slug(slug)
                .build()));
    }

    private Set<BlogCategory> resolveCategories(List<String> categories) {
        if (categories == null) {
            return Set.of();
        }
        return categories.stream()
            .filter(StringUtils::hasText)
            .map(this::resolveCategory)
            .collect(Collectors.toSet());
    }

    private BlogCategory resolveCategory(String raw) {
        String slug = slugify(raw);
        return blogCategoryRepository.findBySlug(slug)
            .orElseGet(() -> blogCategoryRepository.save(BlogCategory.builder()
                .name(raw)
                .slug(slug)
                .description(raw)
                .build()));
    }

    private void attachMediaList(Blog blog, User owner, List<BlogMediaRequest> mediaRequests) {
        if (mediaRequests == null) {
            return;
        }
        mediaRequests.forEach(mediaRequest -> {
            BlogMedia media = BlogMedia.builder()
                .blog(blog)
                .owner(owner)
                .mediaType(mediaRequest.getMediaType())
                .objectKey(mediaRequest.getObjectKey())
                .url(mediaRequest.getUrl())
                .sortOrder(mediaRequest.getSortOrder() != null ? mediaRequest.getSortOrder() : 0)
                .build();
            blogMediaRepository.save(media);
        });
    }

    private User loadCurrentUser() {
        UserPrincipal principal = SecurityUtils.getCurrentUser();
        if (principal == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return userRepository.findById(principal.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void enforceReadPermission(Blog blog) {
        if (currentUserHasPermission(PermissionCodes.BLOG_READ)) {
            return;
        }
        enforceWritePermission(blog);
    }

    private void enforceWritePermission(Blog blog) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        if (!currentUserHasPermission(PermissionCodes.BLOG_WRITE) && !blog.getAuthor().getId().equals(current.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Not allowed to modify blog");
        }
    }

    private String slugify(String value) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("[\\p{InCombiningDiacriticalMarks}]+", "");
        return normalized.toLowerCase(Locale.ENGLISH)
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("(^-|-$)", "");
    }

    private String sanitizeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "file";
        }
        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
    }

    private boolean currentUserHasPermission(String permission) {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        return current != null && current.getPermissions() != null && current.getPermissions().contains(permission);
    }

    private void notifyFollowersOnPublish(Blog blog) {
        Set<Long> recipients = new HashSet<>();
        userFollowAuthorRepository.findByAuthorId(blog.getAuthor().getId())
            .forEach(rel -> recipients.add(rel.getFollower().getId()));
        userFollowBlogRepository.findByBlogId(blog.getId())
            .forEach(rel -> recipients.add(rel.getFollower().getId()));
        recipients.remove(blog.getAuthor().getId());
        if (!recipients.isEmpty()) {
            List<Notification> notifications = recipients.stream()
                .map(userId -> Notification.builder()
                    .user(userRepository.getReferenceById(userId))
                    .title("New blog from " + safeAuthorName(blog.getAuthor()))
                    .content(blog.getTitle())
                    .status("PENDING")
                    .build())
                .toList();
            notificationRepository.saveAll(notifications);
        }
        publishRealtimeEvent(BlogRealtimeEvent.builder()
            .type("PUBLISH")
            .blogId(blog.getId())
            .actorId(blog.getAuthor().getId())
            .actorName(safeAuthorName(blog.getAuthor()))
            .payload(blog.getTitle())
            .timestamp(Instant.now())
            .build());
        evictBlogCache(blog.getId());
    }

    private void publishRealtimeEvent(BlogRealtimeEvent event) {
        redisPubSubService.ifPresent(service -> service.publish(eventChannel, event));
    }

    private String safeAuthorName(User author) {
        return StringUtils.hasText(author.getFullName()) ? author.getFullName() : author.getUsername();
    }

    private String cacheKey(Long blogId) {
        return blogCachePrefix + ":" + blogId;
    }

    private Optional<BlogResponse> readBlogCache(Long blogId) {
        return redisJsonService.flatMap(service -> service.getJson(cacheKey(blogId), BlogResponse.class));
    }

    private void cacheBlogResponse(Long blogId, BlogResponse response) {
        redisJsonService.ifPresent(service ->
            service.setJson(cacheKey(blogId), response, Duration.ofSeconds(blogCacheTtlSeconds)));
    }

    private void evictBlogCache(Long blogId) {
        redisJsonService.ifPresent(service -> service.delete(cacheKey(blogId)));
    }
}

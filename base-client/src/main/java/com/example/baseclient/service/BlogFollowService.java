package com.example.baseclient.service;

import com.example.baseclient.service.impl.BlogFollowServiceImpl;
import com.example.basemodel.domain.entity.Blog;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.entity.UserFollowAuthor;
import com.example.basemodel.domain.entity.UserFollowAuthorId;
import com.example.basemodel.domain.entity.UserFollowBlog;
import com.example.basemodel.domain.entity.UserFollowBlogId;
import com.example.basemodel.domain.entity.UserProfile;
import com.example.basemodel.domain.enums.BlogStatus;
import com.example.basemodel.dto.blog.FollowStatusResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.BlogRepository;
import com.example.basemodel.repository.UserFollowAuthorRepository;
import com.example.basemodel.repository.UserFollowBlogRepository;
import com.example.basemodel.repository.UserProfileRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BlogFollowService extends BaseService implements BlogFollowServiceImpl {

    private final UserFollowAuthorRepository userFollowAuthorRepository;
    private final UserFollowBlogRepository userFollowBlogRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    private final BlogRepository blogRepository;

    public BlogFollowService(UserFollowAuthorRepository userFollowAuthorRepository,
                             UserFollowBlogRepository userFollowBlogRepository,
                             UserProfileRepository userProfileRepository,
                             UserRepository userRepository,
                             BlogRepository blogRepository) {
        this.userFollowAuthorRepository = userFollowAuthorRepository;
        this.userFollowBlogRepository = userFollowBlogRepository;
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
        this.blogRepository = blogRepository;
    }

    @Override
    public FollowStatusResponse followAuthor(Long authorId) {
        User follower = loadCurrentUser();
        if (follower.getId().equals(authorId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Cannot follow yourself");
        }
        User author = userRepository.findById(authorId).orElseThrow(() -> new NotFoundException("Author not found"));
        UserFollowAuthorId id = new UserFollowAuthorId(follower.getId(), authorId);
        if (!userFollowAuthorRepository.existsById(id)) {
            userFollowAuthorRepository.save(UserFollowAuthor.builder()
                .id(id)
                .follower(follower)
                .author(author)
                .build());
            incrementFollowing(follower, 1);
            incrementFollowers(author, 1);
        }
        long count = userFollowAuthorRepository.countByAuthorId(authorId);
        return FollowStatusResponse.builder().following(true).followerCount(count).build();
    }

    @Override
    public FollowStatusResponse unfollowAuthor(Long authorId) {
        User follower = loadCurrentUser();
        User author = userRepository.findById(authorId).orElseThrow(() -> new NotFoundException("Author not found"));
        UserFollowAuthorId id = new UserFollowAuthorId(follower.getId(), authorId);
        if (userFollowAuthorRepository.existsById(id)) {
            userFollowAuthorRepository.deleteById(id);
            incrementFollowing(follower, -1);
            incrementFollowers(author, -1);
        }
        long count = userFollowAuthorRepository.countByAuthorId(authorId);
        return FollowStatusResponse.builder().following(false).followerCount(count).build();
    }

    @Override
    public FollowStatusResponse followBlog(Long blogId) {
        User follower = loadCurrentUser();
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        ensurePublished(blog);
        UserFollowBlogId id = new UserFollowBlogId(follower.getId(), blogId);
        if (!userFollowBlogRepository.existsById(id)) {
            userFollowBlogRepository.save(UserFollowBlog.builder()
                .id(id)
                .follower(follower)
                .blog(blog)
                .build());
            incrementFollowing(follower, 1);
        }
        long count = userFollowBlogRepository.countByBlogId(blogId);
        return FollowStatusResponse.builder().following(true).followerCount(count).build();
    }

    @Override
    public FollowStatusResponse unfollowBlog(Long blogId) {
        User follower = loadCurrentUser();
        blogRepository.findById(blogId).orElseThrow(() -> new NotFoundException("Blog not found"));
        UserFollowBlogId id = new UserFollowBlogId(follower.getId(), blogId);
        if (userFollowBlogRepository.existsById(id)) {
            userFollowBlogRepository.deleteById(id);
            incrementFollowing(follower, -1);
        }
        long count = userFollowBlogRepository.countByBlogId(blogId);
        return FollowStatusResponse.builder().following(false).followerCount(count).build();
    }

    private User loadCurrentUser() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return userRepository.findById(current.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void incrementFollowers(User author, int delta) {
        UserProfile profile = ensureProfile(author);
        profile.setFollowerCount(Math.max(0, safeValue(profile.getFollowerCount()) + delta));
        userProfileRepository.save(profile);
    }

    private void incrementFollowing(User user, int delta) {
        UserProfile profile = ensureProfile(user);
        profile.setFollowingCount(Math.max(0, safeValue(profile.getFollowingCount()) + delta));
        userProfileRepository.save(profile);
    }

    private UserProfile ensureProfile(User user) {
        return userProfileRepository.findById(user.getId())
            .orElseGet(() -> userProfileRepository.save(UserProfile.builder()
                .user(user)
                .displayName(user.getFullName())
                .build()));
    }

    private void ensurePublished(Blog blog) {
        if (blog.getStatus() != BlogStatus.PUBLISHED) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Blog is not published");
        }
    }

    private int safeValue(Integer value) {
        return value == null ? 0 : value;
    }
}

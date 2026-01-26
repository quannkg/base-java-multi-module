package com.example.baseclient.controller;

import com.example.baseclient.service.impl.BlogFollowServiceImpl;
import com.example.basemodel.dto.blog.FollowStatusResponse;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/follow")
@Tag(name = "Blog Follow")
public class BlogFollowController {

    private final BlogFollowServiceImpl blogFollowService;

    public BlogFollowController(BlogFollowServiceImpl blogFollowService) {
        this.blogFollowService = blogFollowService;
    }

    @PostMapping("/authors/{authorId}")
    @Operation(summary = "Follow author")
    public ApiResponse<FollowStatusResponse> followAuthor(@PathVariable Long authorId) {
        return ApiResponse.success(blogFollowService.followAuthor(authorId), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/authors/{authorId}")
    public ApiResponse<FollowStatusResponse> unfollowAuthor(@PathVariable Long authorId) {
        return ApiResponse.success(blogFollowService.unfollowAuthor(authorId), TraceIdHolder.getTraceId());
    }

    @PostMapping("/blogs/{blogId}")
    @Operation(summary = "Follow blog")
    public ApiResponse<FollowStatusResponse> followBlog(@PathVariable Long blogId) {
        return ApiResponse.success(blogFollowService.followBlog(blogId), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/blogs/{blogId}")
    public ApiResponse<FollowStatusResponse> unfollowBlog(@PathVariable Long blogId) {
        return ApiResponse.success(blogFollowService.unfollowBlog(blogId), TraceIdHolder.getTraceId());
    }
}

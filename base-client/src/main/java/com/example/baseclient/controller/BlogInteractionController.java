package com.example.baseclient.controller;

import com.example.baseclient.service.impl.BlogInteractionServiceImpl;
import com.example.basemodel.dto.blog.BlogCommentRequest;
import com.example.basemodel.dto.blog.BlogCommentResponse;
import com.example.basemodel.dto.blog.BlogCommentUpdateRequest;
import com.example.basemodel.dto.blog.BlogLikeResponse;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/blogs/{blogId}")
@Tag(name = "Blog Interactions")
public class BlogInteractionController {

    private final BlogInteractionServiceImpl blogInteractionService;

    public BlogInteractionController(BlogInteractionServiceImpl blogInteractionService) {
        this.blogInteractionService = blogInteractionService;
    }

    @PostMapping("/likes/toggle")
    @Operation(summary = "Toggle like for current user")
    public ApiResponse<BlogLikeResponse> toggleLike(@PathVariable Long blogId) {
        return ApiResponse.success(blogInteractionService.toggleLike(blogId), TraceIdHolder.getTraceId());
    }

    @GetMapping("/comments")
    @Operation(summary = "List comments (tree up to 3 levels)")
    public ApiResponse<PageResponse<BlogCommentResponse>> listComments(@PathVariable Long blogId,
                                                                       @RequestParam(defaultValue = "0") Integer page,
                                                                       @RequestParam(defaultValue = "20") Integer size) {
        return ApiResponse.success(blogInteractionService.listComments(blogId, page, size), TraceIdHolder.getTraceId());
    }

    @PostMapping("/comments")
    public ApiResponse<BlogCommentResponse> createComment(@PathVariable Long blogId,
                                                          @Valid @RequestBody BlogCommentRequest request) {
        return ApiResponse.success(blogInteractionService.createComment(blogId, request), TraceIdHolder.getTraceId());
    }

    @PutMapping("/comments/{commentId}")
    public ApiResponse<BlogCommentResponse> updateComment(@PathVariable Long blogId,
                                                          @PathVariable Long commentId,
                                                          @Valid @RequestBody BlogCommentUpdateRequest request) {
        return ApiResponse.success(blogInteractionService.updateComment(blogId, commentId, request),
            TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<Void> deleteComment(@PathVariable Long blogId, @PathVariable Long commentId) {
        blogInteractionService.deleteComment(blogId, commentId);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}

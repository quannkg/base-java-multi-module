package com.example.baseclient.controller;

import com.example.baseclient.dto.BlogSearchDocument;
import com.example.baseclient.service.BlogSearchService;
import com.example.baseclient.service.impl.BlogServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.blog.BlogCreateRequest;
import com.example.basemodel.dto.blog.BlogMediaRequest;
import com.example.basemodel.dto.blog.BlogMediaResponse;
import com.example.basemodel.dto.blog.BlogMediaUploadRequest;
import com.example.basemodel.dto.blog.BlogMediaUploadResponse;
import com.example.basemodel.dto.blog.BlogResponse;
import com.example.basemodel.dto.blog.BlogUpdateRequest;
import com.example.basemodel.dto.blog.BlogVersionRequest;
import com.example.basemodel.dto.blog.BlogVersionResponse;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basesecurity.annotation.RequirePermission;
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
@RequestMapping("/blogs")
@Tag(name = "Blogs")
public class BlogController {

    private final BlogServiceImpl blogService;
    private final BlogSearchService blogSearchService;

    public BlogController(BlogServiceImpl blogService,
                          BlogSearchService blogSearchService) {
        this.blogService = blogService;
        this.blogSearchService = blogSearchService;
    }

    @GetMapping
    @RequirePermission(PermissionCodes.BLOG_READ)
    @Operation(summary = "List blogs")
    public ApiResponse<PageResponse<BlogResponse>> search(@RequestParam(required = false) String keyword,
                                                          @RequestParam(defaultValue = "0") Integer page,
                                                          @RequestParam(defaultValue = "20") Integer size,
                                                          @RequestParam(required = false) String sort) {
        return ApiResponse.success(blogService.search(keyword, page, size, sort), TraceIdHolder.getTraceId());
    }

    @GetMapping("/{id}")
    @RequirePermission(PermissionCodes.BLOG_READ)
    public ApiResponse<BlogResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(blogService.get(id), TraceIdHolder.getTraceId());
    }

    @PostMapping
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<BlogResponse> create(@Valid @RequestBody BlogCreateRequest request) {
        return ApiResponse.success(blogService.create(request), TraceIdHolder.getTraceId());
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<BlogResponse> update(@PathVariable Long id, @Valid @RequestBody BlogUpdateRequest request) {
        return ApiResponse.success(blogService.update(id, request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        blogService.delete(id);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }

    @PostMapping("/{id}/versions")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<BlogVersionResponse> createVersion(@PathVariable Long id,
                                                          @Valid @RequestBody BlogVersionRequest request) {
        return ApiResponse.success(blogService.createVersion(id, request), TraceIdHolder.getTraceId());
    }

    @PostMapping("/{id}/media")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<BlogMediaResponse> addMedia(@PathVariable Long id,
                                                   @Valid @RequestBody BlogMediaRequest request) {
        return ApiResponse.success(blogService.addMedia(id, request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}/media/{mediaId}")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<Void> removeMedia(@PathVariable Long id, @PathVariable Long mediaId) {
        blogService.removeMedia(id, mediaId);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }

    @PostMapping("/media/presign")
    @RequirePermission(PermissionCodes.BLOG_WRITE)
    public ApiResponse<BlogMediaUploadResponse> createUploadUrl(@Valid @RequestBody BlogMediaUploadRequest request) {
        return ApiResponse.success(blogService.createUploadUrl(request), TraceIdHolder.getTraceId());
    }

    @GetMapping("/search/fulltext")
    @RequirePermission(PermissionCodes.BLOG_READ)
    @Operation(summary = "Full text search blogs via Elasticsearch")
    public ApiResponse<PageResponse<BlogSearchDocument>> searchFullText(@RequestParam(required = false) String keyword,
                                                                        @RequestParam(defaultValue = "0") Integer page,
                                                                        @RequestParam(defaultValue = "20") Integer size) {
        return ApiResponse.success(blogSearchService.search(keyword, page, size), TraceIdHolder.getTraceId());
    }
}

package com.example.baseclient.service.impl;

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

public interface BlogServiceImpl {

    PageResponse<BlogResponse> search(String keyword, Integer page, Integer size, String sort);

    BlogResponse get(Long id);

    BlogResponse create(BlogCreateRequest request);

    BlogResponse update(Long id, BlogUpdateRequest request);

    void delete(Long id);

    BlogVersionResponse createVersion(Long blogId, BlogVersionRequest request);

    BlogMediaResponse addMedia(Long blogId, BlogMediaRequest request);

    void removeMedia(Long blogId, Long mediaId);

    BlogMediaUploadResponse createUploadUrl(BlogMediaUploadRequest request);
}

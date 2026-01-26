package com.example.baseclient.service.impl;

import com.example.basemodel.dto.blog.BlogCommentRequest;
import com.example.basemodel.dto.blog.BlogCommentResponse;
import com.example.basemodel.dto.blog.BlogCommentUpdateRequest;
import com.example.basemodel.dto.blog.BlogLikeResponse;
import com.example.basemodel.dto.common.PageResponse;

public interface BlogInteractionServiceImpl {

    BlogLikeResponse toggleLike(Long blogId);

    PageResponse<BlogCommentResponse> listComments(Long blogId, Integer page, Integer size);

    BlogCommentResponse createComment(Long blogId, BlogCommentRequest request);

    BlogCommentResponse updateComment(Long blogId, Long commentId, BlogCommentUpdateRequest request);

    void deleteComment(Long blogId, Long commentId);
}

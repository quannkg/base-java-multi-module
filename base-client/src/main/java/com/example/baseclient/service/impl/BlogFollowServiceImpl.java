package com.example.baseclient.service.impl;

import com.example.basemodel.dto.blog.FollowStatusResponse;

public interface BlogFollowServiceImpl {

    FollowStatusResponse followAuthor(Long authorId);

    FollowStatusResponse unfollowAuthor(Long authorId);

    FollowStatusResponse followBlog(Long blogId);

    FollowStatusResponse unfollowBlog(Long blogId);
}

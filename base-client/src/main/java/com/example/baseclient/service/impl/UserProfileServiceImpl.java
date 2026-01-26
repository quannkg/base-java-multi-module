package com.example.baseclient.service.impl;

import com.example.basemodel.dto.user.MeResponse;
import com.example.basemodel.dto.user.UserProfileDto;
import com.example.basemodel.dto.user.UserProfileUpdateRequest;

public interface UserProfileServiceImpl {
    MeResponse currentProfile();
    UserProfileDto updateProfile(UserProfileUpdateRequest request);
}

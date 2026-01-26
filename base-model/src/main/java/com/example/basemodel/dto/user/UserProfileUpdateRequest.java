package com.example.basemodel.dto.user;

import lombok.Data;

@Data
public class UserProfileUpdateRequest {
    private String firstName;
    private String lastName;
    private String nickname;
    private String pseudonym;
    private String gender;
    private String phoneNumber;
    private String email;
    private String address;
    private String displayName;
    private String avatarUrl;
    private String bio;
}

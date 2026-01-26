package com.example.basemodel.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterConfirmRequest {

    @NotBlank
    private String verificationId;

    @NotBlank
    @Size(min = 4, max = 16)
    private String otp;
}

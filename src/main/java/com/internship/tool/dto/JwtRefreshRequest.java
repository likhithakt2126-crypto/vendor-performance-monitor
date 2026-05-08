package com.internship.tool.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class JwtRefreshRequest {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}

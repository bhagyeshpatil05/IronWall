package com.example.IronWall.DTOClasses;

import lombok.AllArgsConstructor;
import lombok.Data;

// TokenResponse.java
@AllArgsConstructor
@Data
public class TokenResponse {
    private String accessToken;
    private String refreshToken;
    private String userStatus;
}

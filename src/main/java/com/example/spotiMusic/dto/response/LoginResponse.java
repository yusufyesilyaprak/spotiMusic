package com.example.spotiMusic.dto.response;

import com.example.spotiMusic.enums.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String accessToken;
    private String tokenType;
    private Role role;
}
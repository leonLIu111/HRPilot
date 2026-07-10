package com.miaopin.modules.auth.dto;

public record AuthUserResponse(
        String id,
        String username,
        String displayName,
        String role
) {
}

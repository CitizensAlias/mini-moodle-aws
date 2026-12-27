package com.example.mini.moodle.aws.user.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.time.Instant;
import java.util.UUID;

/** Response with user data. */
public record UserResponse(UUID userId, String username, Boolean isAdmin, Instant createdAt)
    implements ApiResponse {}

package com.example.mini.moodle.aws.jwt.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;

/** Response with token. */
public record TokenResponse(String token) implements ApiResponse {}

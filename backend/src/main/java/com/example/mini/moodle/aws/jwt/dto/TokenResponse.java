package com.example.mini.moodle.aws.jwt.dto;

import com.example.mini.moodle.aws.dto.ApiResponse;

public record TokenResponse(String token) implements ApiResponse {}

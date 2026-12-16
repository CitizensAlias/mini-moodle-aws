package com.example.mini.moodle.aws.jwt.dto;

import com.example.mini.moodle.aws.dto.ApiResponse;

/** Response with message. */
public record MessageResponse(String message) implements ApiResponse {}

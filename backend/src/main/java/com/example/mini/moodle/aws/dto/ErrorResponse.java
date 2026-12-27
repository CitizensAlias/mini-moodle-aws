package com.example.mini.moodle.aws.dto;

/** Response with error message. */
public record ErrorResponse(String error) implements ApiResponse {}

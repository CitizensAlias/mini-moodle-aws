package com.example.mini.moodle.aws.user.dto.request;

/** User create request with new user data. */
public record UserCreateRequest(String username, String temporaryPassword) {}

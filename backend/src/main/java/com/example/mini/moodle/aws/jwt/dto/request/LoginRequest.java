package com.example.mini.moodle.aws.jwt.dto.request;

/** Login request with username and password. */
public record LoginRequest(String username, String password) {}

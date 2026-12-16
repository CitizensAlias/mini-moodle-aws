package com.example.mini.moodle.aws.jwt.dto;

/** Login request with username and password. */
public record LoginRequest(String username, String password) {}

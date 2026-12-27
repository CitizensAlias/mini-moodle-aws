package com.example.mini.moodle.aws.materials.dto.request;

import com.example.mini.moodle.aws.dto.ApiResponse;

/** Material update request with new material data. */
public record MaterialUpdateRequest(String displayName, String description, String content)
    implements ApiResponse {}

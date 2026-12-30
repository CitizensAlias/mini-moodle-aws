package com.example.mini.moodle.aws.materials.dto.request;

import com.example.mini.moodle.aws.dto.ApiResponse;

/** Material create request with new material data. */
public record MaterialCreateRequest(
    String materialType, String displayName, String description, String content)
    implements ApiResponse {}

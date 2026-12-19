package com.example.mini.moodle.aws.materials.material.dto.request;

import com.example.mini.moodle.aws.dto.ApiResponse;

/** Material create request with new material data. */
public record MaterialCreateRequest(String type, String displayName, String description)
    implements ApiResponse {}

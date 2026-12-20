package com.example.mini.moodle.aws.materials.dto.request;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.util.UUID;

/** User-material-access request with data. */
public record UserMaterialAccessRequest(UUID userId, UUID materialId) implements ApiResponse {}

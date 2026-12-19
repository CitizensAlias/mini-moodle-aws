package com.example.mini.moodle.aws.materials.material.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.util.List;

/** Response with list of material data. */
public record MaterialListResponse(List<MaterialResponse> materials) implements ApiResponse {}

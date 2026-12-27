package com.example.mini.moodle.aws.user.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.util.List;

/** Response with list of user data. */
public record UserListResponse(List<UserResponse> users) implements ApiResponse {}

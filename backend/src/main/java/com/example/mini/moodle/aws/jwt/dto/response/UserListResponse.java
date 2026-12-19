package com.example.mini.moodle.aws.jwt.dto.response;

import com.example.mini.moodle.aws.dto.ApiResponse;
import java.util.List;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;

/** Response with list of user data. */
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP"},
    justification =
        "Intentional: UserResponse is an internal record, and its mutable "
            + "components are not exposed or modified outside its owning code.")
public record UserListResponse(List<UserResponse> users) implements ApiResponse {}

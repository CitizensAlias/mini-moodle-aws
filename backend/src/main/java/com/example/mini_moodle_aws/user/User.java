package com.example.mini_moodle_aws.user;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class User {
    private UUID userId;
    private String username;
    private String password;
    private Boolean admin;
    private Instant createAt;
}

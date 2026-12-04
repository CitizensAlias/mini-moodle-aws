package com.example.mini_moodle_aws;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// TODO - Remove JDBC autoconfigure exclusion when Data Source is configurable.
@SpringBootTest(
        useMainMethod = SpringBootTest.UseMainMethod.ALWAYS,
        properties = "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"
)
class MiniMoodleAwsApplicationTest {

    @Test
    void contextLoads() {
    }
}

package com.example.mini_moodle_aws.user;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
@SpringBootTest
class UserRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18-alpine")
            .withCopyFileToContainer(MountableFile.forHostPath("../database/init/01-init.sql"), "/docker-entrypoint-initdb.d/01-init.sql");

    @Autowired
    JdbcTemplate jdbcTemplate;

    private UserRepository userRepository;
    private User testUser;

    @BeforeEach
    void setup() {
        userRepository = new UserRepository(jdbcTemplate);
        testUser = User.builder()
                .username("")
                .password("test")
                .admin(Boolean.TRUE)
                .createAt(Instant.now())
                .build();
    }

    @Test
    void saveUserAndFindByUsername() {
        testUser.setUsername("saveUserAndFindByUsername");
        userRepository.save(testUser);
        assertThat(userRepository.findByUserName(testUser.getUsername())).isPresent();
    }

    @Test
    void saveUserWithNullAdminAndFindByUsername() {
        testUser.setUsername("saveUserWithNullAdminAndFindByUsername");
        testUser.setAdmin(null);
        userRepository.save(testUser);
        assertThat(userRepository.findByUserName(testUser.getUsername())).isPresent();
    }

    @Test
    void saveUserWithNullCreatedAtAndFindByUsername() {
        testUser.setUsername("saveUserWithNullCreatedAtAndFindByUsername");
        testUser.setCreateAt(null);
        userRepository.save(testUser);
        assertThat(userRepository.findByUserName(testUser.getUsername())).isPresent();
    }

    @Test
    void findsEmptyByNullUsername() {
        assertEquals(Optional.empty(), userRepository.findByUserName(null));
    }

    @Test
    void findsEmptyByEmptyUsername() {
        assertEquals(Optional.empty(), userRepository.findByUserName(""));
    }

    @Test
    void findsEmptyForUnknownUser() {
        assertThat(userRepository.findByUserName("unknown")).isEmpty();
    }

    @Test
    void rejectsToSaveNullUser() {
        assertThatThrownBy(() -> userRepository.save(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void rejectsToSaveUserWithNoData() {
        User emptyUser = User.builder().build();
        assertThatThrownBy(() -> userRepository.save(emptyUser)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsToSaveUserWithNoUsername() {
        testUser.setUsername(null);
        assertThatThrownBy(() -> userRepository.save(testUser)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsToSaveUserWithNoPassword() {
        testUser.setUsername("rejectsToSaveUserWithNoPassword");
        testUser.setPassword(null);
        assertThatThrownBy(() -> userRepository.save(testUser)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsToSaveUserWithDuplicateName() {
        testUser.setUsername("rejectsToSaveUserWithDuplicateName");
        userRepository.save(testUser);
        assertThatThrownBy(() -> userRepository.save(testUser)).isInstanceOf(DuplicateKeyException.class);
    }
}

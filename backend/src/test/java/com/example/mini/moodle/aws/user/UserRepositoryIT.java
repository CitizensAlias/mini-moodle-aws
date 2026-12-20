package com.example.mini.moodle.aws.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@Testcontainers
@SpringBootTest
class UserRepositoryIT {

  @Container @ServiceConnection
  static PostgreSQLContainer postgreSQLContainer =
      new PostgreSQLContainer("postgres:18-alpine")
          .withCopyFileToContainer(
              MountableFile.forHostPath("../docker/database/init/01-init.sql"),
              "/docker-entrypoint-initdb.d/01-init.sql");

  @Autowired JdbcTemplate jdbcTemplate;
  @Autowired private PasswordEncoder passwordEncoder;

  private UserRepository userRepository;
  private User testUser;

  @BeforeEach
  void setup() {
    userRepository = new UserRepository(jdbcTemplate);
    testUser =
        User.builder()
            .username("")
            .password(passwordEncoder.encode(UUID.randomUUID().toString()))
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();
  }

  @Test
  void saveUserAndFindByUsername() {
    testUser.setUsername("saveUserAndFindByUsername");
    userRepository.save(testUser);
    assertThat(userRepository.findByUsername(testUser.getUsername())).isPresent();
  }

  @Test
  void updateUser() {
    testUser.setUsername("updateUser");
    userRepository.save(testUser);
    Optional<User> savedUser = userRepository.findByUsername("updateUser");
    assertThat(savedUser).isPresent();
    savedUser.get().setPassword("updateUser");
    userRepository.update(savedUser.get());
    Optional<User> updatedUser = userRepository.findByUsername("updateUser");
    assertThat(updatedUser).isPresent();
    assertEquals("updateUser", updatedUser.get().getPassword());
  }

  @Test
  void rejectsToSaveNullUser() {
    assertThatThrownBy(() -> userRepository.save(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void rejectsToSaveUserWithNoData() {
    User emptyUser = User.builder().build();
    assertThatThrownBy(() -> userRepository.save(emptyUser))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void rejectsToSaveUserWithNoUsername() {
    testUser.setUsername(null);
    assertThatThrownBy(() -> userRepository.save(testUser))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void rejectsToSaveUserWithNoPassword() {
    testUser.setUsername("rejectsToSaveUserWithNoPassword");
    testUser.setPassword(null);
    assertThatThrownBy(() -> userRepository.save(testUser))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void rejectsToSaveUserWithDuplicateName() {
    testUser.setUsername("rejectsToSaveUserWithDuplicateName");
    userRepository.save(testUser);
    assertThatThrownBy(() -> userRepository.save(testUser))
        .isInstanceOf(DuplicateKeyException.class);
  }

  @Test
  void findById() {
    testUser.setUsername("findById");
    userRepository.save(testUser);
    Optional<User> foundUserByUsername = userRepository.findByUsername("findById");
    assertThat(foundUserByUsername).isPresent();
    Optional<User> foundUserById =
        userRepository.findByUserId(foundUserByUsername.get().getUserId());
    assertThat(foundUserById).isPresent();
  }

  @Test
  void findsEmptyByNullUserId() {
    assertEquals(Optional.empty(), userRepository.findByUserId(null));
  }

  @Test
  void findsEmptyForUnknownUserId() {
    assertThat(userRepository.findByUserId(UUID.randomUUID())).isEmpty();
  }

  @Test
  void findAllUsersEmptyResult() {
    userRepository.deleteAll();
    assertThat(userRepository.findAll()).isEmpty();
  }

  @Test
  void findAllUsers() {
    userRepository.deleteAll();
    testUser.setUsername("findAllUsers1");
    userRepository.save(testUser);
    testUser.setUsername("findAllUsers2");
    userRepository.save(testUser);
    testUser.setUsername("findAllUsers3");
    userRepository.save(testUser);
    assertThat(userRepository.findAll()).hasSize(3);
  }

  @Test
  void deleteUserById() {
    testUser.setUsername("deleteUserById");
    userRepository.save(testUser);
    Optional<User> foundUserByUsername = userRepository.findByUsername("deleteUserById");
    assertThat(foundUserByUsername).isPresent();
    userRepository.delete(foundUserByUsername.get());
    Optional<User> notFoundUserByUsername = userRepository.findByUsername("deleteUserById");
    assertThat(notFoundUserByUsername).isEmpty();
  }

  @Test
  void deleteNotExistingUser() {
    assertThatThrownBy(() -> userRepository.delete(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteAllUsersEmptyResult() {
    testUser.setUsername("saveUserWithNullCreatedAtAndFindByUserId");
    userRepository.save(testUser);
    assertThat(userRepository.findAll()).isNotEmpty();
    userRepository.deleteAll();
    assertThat(userRepository.findAll()).isEmpty();
  }
}

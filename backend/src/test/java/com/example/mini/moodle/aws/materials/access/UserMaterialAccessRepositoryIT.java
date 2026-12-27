package com.example.mini.moodle.aws.materials.access;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.mini.moodle.aws.materials.material.MaterialRepository;
import com.example.mini.moodle.aws.materials.models.MaterialType;
import com.example.mini.moodle.aws.materials.models.TextMaterial;
import com.example.mini.moodle.aws.user.UserRepository;
import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@Testcontainers
@SpringBootTest
public class UserMaterialAccessRepositoryIT {

  @Container @ServiceConnection
  static PostgreSQLContainer postgreSQLContainer =
      new PostgreSQLContainer("postgres:18-alpine")
          .withCopyFileToContainer(
              MountableFile.forHostPath("../docker/database/init/01-init.sql"),
              "/docker-entrypoint-initdb.d/01-init.sql");

  @Autowired JdbcTemplate jdbcTemplate;
  private UUID userId;
  private UUID materialId;
  private UserMaterialAccessRepository userMaterialAccessRepository;
  private UserRepository userRepository;
  private MaterialRepository materialRepository;
  private UserMaterialAccess userMaterialAccess;
  private User testUser;
  private TextMaterial testTextMaterial;

  @BeforeEach
  void setup() {
    userMaterialAccessRepository = new UserMaterialAccessRepository(jdbcTemplate);
    userRepository = new UserRepository(jdbcTemplate);
    materialRepository = new MaterialRepository(jdbcTemplate);

    testUser =
        User.builder()
            .username(UUID.randomUUID().toString())
            .password(UUID.randomUUID().toString())
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();
    userId = userRepository.save(testUser);

    testTextMaterial =
        TextMaterial.builder()
            .type(MaterialType.TEXT)
            .displayName(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString())
            .createdAt(Instant.now())
            .content(UUID.randomUUID().toString())
            .build();
    materialId = materialRepository.save(testTextMaterial);
    testTextMaterial.setMaterialId(materialId);

    userMaterialAccess = UserMaterialAccess.builder().userId(userId).materialId(materialId).build();
  }

  @Test
  void saveUserMaterialAccessAndFindByUserId() {
    userMaterialAccessRepository.save(userMaterialAccess);
    Assertions.assertThat(userMaterialAccessRepository.findByUserId(userId)).isNotEmpty();
    Assertions.assertThat(userMaterialAccessRepository.findByUserId(userId))
        .contains(userMaterialAccess);
  }

  @Test
  void saveUserMaterialAccessAndFindByMaterialId() {
    userMaterialAccessRepository.save(userMaterialAccess);
    Assertions.assertThat(userMaterialAccessRepository.findByMaterialId(materialId)).isNotEmpty();
    Assertions.assertThat(userMaterialAccessRepository.findByMaterialId(materialId))
        .contains(userMaterialAccess);
  }

  @Test
  void rejectsToSaveUserMaterialAccessWithNoData() {
    UserMaterialAccess userMaterialAccess = UserMaterialAccess.builder().build();
    assertThatThrownBy(() -> userMaterialAccessRepository.save(userMaterialAccess))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void rejectsToSaveUserMaterialAccessWithNoUserId() {
    UserMaterialAccess userMaterialAccess =
        UserMaterialAccess.builder().materialId(materialId).build();
    assertThatThrownBy(() -> userMaterialAccessRepository.save(userMaterialAccess))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void rejectsToSaveUserMaterialAccessWithNoMaterialId() {
    UserMaterialAccess userMaterialAccess = UserMaterialAccess.builder().userId(userId).build();
    assertThatThrownBy(() -> userMaterialAccessRepository.save(userMaterialAccess))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void findsEmptyByNullUserId() {
    assertEquals(new ArrayList<>(), userMaterialAccessRepository.findByUserId(null));
  }

  @Test
  void findsEmptyForUnknownUserId() {
    Assertions.assertThat(userMaterialAccessRepository.findByUserId(UUID.randomUUID())).isEmpty();
  }

  @Test
  void failDuplicateKey() {
    userMaterialAccessRepository.save(userMaterialAccess);
    assertThatThrownBy(() -> userMaterialAccessRepository.save(userMaterialAccess))
        .isInstanceOf(DuplicateKeyException.class);
  }

  @Test
  void successHasAccess() {
    userMaterialAccessRepository.save(userMaterialAccess);
    assertThat(userMaterialAccessRepository.hasAccess(userId, materialId)).isTrue();
  }

  @Test
  void failHasAccessUnknownUserId() {
    userMaterialAccessRepository.save(userMaterialAccess);
    assertThat(userMaterialAccessRepository.hasAccess(UUID.randomUUID(), materialId)).isFalse();
  }

  @Test
  void findAllMaterials() {
    userMaterialAccessRepository.deleteAll();
    userMaterialAccessRepository.save(userMaterialAccess);
    Assertions.assertThat(userMaterialAccessRepository.findAll()).hasSize(1);
  }

  @Test
  void successDeleteByUserId() {
    userMaterialAccessRepository.deleteAll();
    userMaterialAccessRepository.save(userMaterialAccess);
    Assertions.assertThat(userMaterialAccessRepository.findAll()).hasSize(1);
    userMaterialAccessRepository.delete(userMaterialAccess);
    Assertions.assertThat(userMaterialAccessRepository.findAll()).isEmpty();
  }

  @Test
  void deleteNotExistingUserMaterialAccess() {
    assertThatThrownBy(() -> materialRepository.delete(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteAllMaterialsEmptyResult() {
    Assertions.assertThat(userMaterialAccessRepository.findAll()).isNotEmpty();
    materialRepository.deleteAll();
    Assertions.assertThat(userMaterialAccessRepository.findAll()).isEmpty();
  }
}

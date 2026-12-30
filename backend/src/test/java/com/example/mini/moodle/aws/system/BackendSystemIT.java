package com.example.mini.moodle.aws.system;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.mini.moodle.aws.jwt.dto.request.LoginRequest;
import com.example.mini.moodle.aws.jwt.dto.response.TokenResponse;
import com.example.mini.moodle.aws.materials.dto.request.MaterialCreateRequest;
import com.example.mini.moodle.aws.materials.dto.request.MaterialUpdateRequest;
import com.example.mini.moodle.aws.materials.dto.request.UserMaterialAccessRequest;
import com.example.mini.moodle.aws.materials.dto.response.MaterialListResponse;
import com.example.mini.moodle.aws.materials.dto.response.MaterialResponse;
import com.example.mini.moodle.aws.user.dto.request.UserCreateRequest;
import com.example.mini.moodle.aws.user.dto.response.UserListResponse;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * System tests: the complete backend runs on a real port and is only driven through its HTTP API,
 * backed by a real PostgreSQL. As in local development, S3 is inactive and images are stored in the
 * database.
 */
@Testcontainers
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "app.admin.enabled=false",
      "jwt.expiration=900",
      "s3.bucket.active=false",
      "s3.bucket.name=mini-moodle-system-test",
      "s3.bucket.region=us-east-1"
    })
@Sql("/sql/system-test-data.sql")
class BackendSystemIT {

  @Container @ServiceConnection
  static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

  // Must match src/test/resources/sql/system-test-data.sql
  private static final String ADMIN = "system-admin";
  private static final String ADMIN_PASSWORD = "admin-password";
  private static final String STUDENT = "system-student";
  private static final String STUDENT_PASSWORD = "student-password";
  private static final UUID STUDENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
  private static final UUID TEXT_MATERIAL_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000011");

  private static final String IMAGE_DATA_URI =
      "data:image/gif;base64,R0lGODlhAQABAAD/ACwAAAAAAQABAAACADs=";

  @LocalServerPort private int port;
  @Autowired private JdbcTemplate jdbcTemplate;

  private RestTestClient client;

  @DynamicPropertySource
  static void jwtSecretAI(DynamicPropertyRegistry registry) {
    byte[] secret = new byte[64];
    new SecureRandom().nextBytes(secret);
    String encodedSecret = Base64.getEncoder().encodeToString(secret);
    registry.add("jwt.secret", () -> encodedSecret);
  }

  @BeforeEach
  void setUpAI() {
    client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
  }

  @Test
  void loginReturnsTokenThatIdentifiesUserAI() {
    String token = loginAI(ADMIN, ADMIN_PASSWORD);

    UserResponse me =
        sendAI(HttpMethod.GET, "/api/auth/me", token, null)
            .expectStatus()
            .isOk()
            .expectBody(UserResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(me).isNotNull();
    assertThat(me.username()).isEqualTo(ADMIN);
    assertThat(me.isAdmin()).isTrue();
  }

  @Test
  void adminCreatesUserWhoCanLogInAI() {
    String adminToken = loginAI(ADMIN, ADMIN_PASSWORD);
    UserCreateRequest request = new UserCreateRequest("new-student", "temporary-password");

    UserResponse created =
        sendAI(HttpMethod.POST, "/api/users", adminToken, request)
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(UserResponse.class)
            .returnResult()
            .getResponseBody();

    assertThat(created).isNotNull();
    assertThat(created.userId()).isNotNull();
    assertThat(created.username()).isEqualTo("new-student");
    assertThat(created.isAdmin()).isFalse();

    UserListResponse allUsers =
        sendAI(HttpMethod.GET, "/api/users", adminToken, null)
            .expectStatus()
            .isOk()
            .expectBody(UserListResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(allUsers).isNotNull();
    assertThat(allUsers.users())
        .extracting(UserResponse::username)
        .containsExactlyInAnyOrder(ADMIN, STUDENT, "new-student");

    assertThat(loginAI("new-student", "temporary-password")).isNotBlank();
    sendAI(HttpMethod.POST, "/api/users", adminToken, request).expectStatus().isEqualTo(409);
  }

  @Test
  void studentCannotUseAdminEndpointsAI() {
    String studentToken = loginAI(STUDENT, STUDENT_PASSWORD);

    sendAI(HttpMethod.GET, "/api/users", studentToken, null).expectStatus().isForbidden();
    sendAI(
            HttpMethod.POST,
            "/api/users",
            studentToken,
            new UserCreateRequest("intruder", "some-password"))
        .expectStatus()
        .isForbidden();
    sendAI(
            HttpMethod.POST,
            "/api/materials",
            studentToken,
            new MaterialCreateRequest("TEXT", "Forbidden", null, "content"))
        .expectStatus()
        .isForbidden();

    assertThat(countAI("users")).isEqualTo(2);
    assertThat(countAI("materials")).isEqualTo(1);
  }

  @Test
  void adminCreatesImageMaterialAI() {
    String adminToken = loginAI(ADMIN, ADMIN_PASSWORD);

    MaterialResponse created =
        sendAI(
                HttpMethod.POST,
                "/api/materials",
                adminToken,
                new MaterialCreateRequest("IMAGE", "Diagram", "AWS overview", IMAGE_DATA_URI))
            .expectStatus()
            .is2xxSuccessful()
            .expectBody(MaterialResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(created).isNotNull();
    assertThat(created.materialType()).isEqualTo("IMAGE");
    assertThat(created.displayName()).isEqualTo("Diagram");
    assertThat(created.description()).isEqualTo("AWS overview");

    MaterialResponse fetched =
        sendAI(HttpMethod.GET, "/api/materials/" + created.materialId(), adminToken, null)
            .expectStatus()
            .isOk()
            .expectBody(MaterialResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(fetched).isNotNull();
    assertThat(fetched.content()).isEqualTo(IMAGE_DATA_URI);
  }

  @Test
  void studentSeesMaterialOnlyWhileAccessIsGrantedAI() {
    String adminToken = loginAI(ADMIN, ADMIN_PASSWORD);
    String studentToken = loginAI(STUDENT, STUDENT_PASSWORD);
    String materialPath = "/api/materials/" + TEXT_MATERIAL_ID;
    UserMaterialAccessRequest access = new UserMaterialAccessRequest(STUDENT_ID, TEXT_MATERIAL_ID);

    assertThat(findMyMaterialsAI(studentToken).materials()).isEmpty();
    sendAI(HttpMethod.GET, materialPath, studentToken, null).expectStatus().isUnauthorized();

    sendAI(HttpMethod.POST, "/api/materials/access", adminToken, access)
        .expectStatus()
        .isNoContent();

    assertThat(findMyMaterialsAI(studentToken).materials())
        .extracting(MaterialResponse::content)
        .containsExactly("Introduction to cloud computing");
    sendAI(HttpMethod.GET, materialPath, studentToken, null).expectStatus().isOk();

    sendAI(HttpMethod.DELETE, "/api/materials/access", adminToken, access)
        .expectStatus()
        .isNoContent();

    assertThat(findMyMaterialsAI(studentToken).materials()).isEmpty();
    sendAI(HttpMethod.GET, materialPath, studentToken, null).expectStatus().isUnauthorized();
  }

  @Test
  void adminUpdatesTextMaterialAI() {
    String adminToken = loginAI(ADMIN, ADMIN_PASSWORD);
    String materialPath = "/api/materials/" + TEXT_MATERIAL_ID;

    sendAI(
            HttpMethod.PUT,
            materialPath,
            adminToken,
            new MaterialUpdateRequest("Updated Script", "Lecture 2", "Containers and ECS"))
        .expectStatus()
        .isOk();

    MaterialResponse fetched =
        sendAI(HttpMethod.GET, materialPath, adminToken, null)
            .expectStatus()
            .isOk()
            .expectBody(MaterialResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(fetched).isNotNull();
    assertThat(fetched.materialId()).isEqualTo(TEXT_MATERIAL_ID);
    assertThat(fetched.materialType()).isEqualTo("TEXT");
    assertThat(fetched.displayName()).isEqualTo("Updated Script");
    assertThat(fetched.description()).isEqualTo("Lecture 2");
    assertThat(fetched.content()).isEqualTo("Containers and ECS");
  }

  @Test
  void adminDeletesMaterialAI() {
    String adminToken = loginAI(ADMIN, ADMIN_PASSWORD);
    String materialPath = "/api/materials/" + TEXT_MATERIAL_ID;

    sendAI(HttpMethod.DELETE, materialPath, adminToken, null).expectStatus().isNoContent();

    sendAI(HttpMethod.GET, materialPath, adminToken, null).expectStatus().isNotFound();
    sendAI(HttpMethod.DELETE, materialPath, adminToken, null).expectStatus().isNotFound();
    assertThat(countAI("materials")).isZero();
    assertThat(countAI("text_materials")).isZero();
  }

  private RestTestClient.ResponseSpec sendAI(
      HttpMethod method, String path, String token, Object body) {
    RestTestClient.RequestBodySpec request = client.method(method).uri(path);
    if (token != null) {
      request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
    if (body != null) {
      request.body(body);
    }
    return request.exchange();
  }

  private String loginAI(String username, String password) {
    TokenResponse response =
        sendAI(HttpMethod.POST, "/api/auth/login", null, new LoginRequest(username, password))
            .expectStatus()
            .isOk()
            .expectBody(TokenResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(response).isNotNull();
    assertThat(response.token()).isNotBlank();
    return response.token();
  }

  private MaterialListResponse findMyMaterialsAI(String token) {
    MaterialListResponse response =
        sendAI(HttpMethod.GET, "/api/materials/me", token, null)
            .expectStatus()
            .isOk()
            .expectBody(MaterialListResponse.class)
            .returnResult()
            .getResponseBody();
    assertThat(response).isNotNull();
    return response;
  }

  private Integer countAI(String table) {
    return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
  }
}

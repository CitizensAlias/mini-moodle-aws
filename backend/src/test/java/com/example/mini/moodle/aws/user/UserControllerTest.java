package com.example.mini.moodle.aws.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.jwt.dto.request.PasswordChangeRequest;
import com.example.mini.moodle.aws.user.dto.request.UserCreateRequest;
import com.example.mini.moodle.aws.user.dto.response.UserListResponse;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

  private final UUID userId = UUID.randomUUID();
  private final String username = UUID.randomUUID().toString();
  private final String password = UUID.randomUUID().toString();
  private final String authorization = UUID.randomUUID().toString();
  private final User testUser =
      User.builder()
          .userId(userId)
          .username(username)
          .password(password)
          .admin(Boolean.TRUE)
          .createdAt(Instant.now())
          .build();
  @Mock private UserService userService;
  @Mock private PasswordEncoder passwordEncoder;
  @InjectMocks private UserController userController;

  @Test
  void failMePasswordNoToken() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = userController.mePassword(authorization, null);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Missing or invalid token"), responseEntity.getBody());
  }

  @Test
  void failMePasswordNoBody() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    ResponseEntity<ApiResponse> responseEntity = userController.mePassword(authorization, null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid password"), responseEntity.getBody());
  }

  @Test
  void failMePasswordNoPassword() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    PasswordChangeRequest passwordChangeRequest = new PasswordChangeRequest(null);
    ResponseEntity<ApiResponse> responseEntity =
        userController.mePassword(authorization, passwordChangeRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid password"), responseEntity.getBody());
  }

  @Test
  void successMePassword() {
    testUser.setUserId(null);
    testUser.setAdmin(null);
    testUser.setCreatedAt(null);

    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(passwordEncoder.encode(password)).thenReturn(password);

    PasswordChangeRequest passwordChangeRequest = new PasswordChangeRequest(password);
    ResponseEntity<ApiResponse> responseEntity =
        userController.mePassword(authorization, passwordChangeRequest);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(userService).save(testUser);
  }

  @Test
  void successGetAll() {
    when(userService.findAll()).thenReturn(List.of(testUser));
    ResponseEntity<UserListResponse> responseEntity = userController.all();
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity);
    assertNotNull(responseEntity.getBody());
    assertNotNull(responseEntity.getBody().users());
    assertFalse(responseEntity.getBody().users().isEmpty());
  }

  @Test
  void failUserNullUserId() {
    ResponseEntity<ApiResponse> responseEntity = userController.getUser(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failUserNotFound() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = userController.getUser(userId);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("User not found"), responseEntity.getBody());
  }

  @Test
  void successUserFound() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.of(testUser));
    ResponseEntity<ApiResponse> responseEntity = userController.getUser(userId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        new UserResponse(
            testUser.getUserId(),
            testUser.getUsername(),
            testUser.getAdmin(),
            testUser.getCreatedAt()),
        responseEntity.getBody());
  }

  @Test
  void failCreateUserEmptyBody() {
    ResponseEntity<ApiResponse> responseEntity = userController.create(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateUserEmptyUsername() {
    UserCreateRequest userCreateRequest = new UserCreateRequest(null, password);
    ResponseEntity<ApiResponse> responseEntity = userController.create(userCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateUserEmptyPassword() {
    UserCreateRequest userCreateRequest = new UserCreateRequest(username, null);
    ResponseEntity<ApiResponse> responseEntity = userController.create(userCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateUserWithUsernameAlreadyExists() {
    when(userService.findByUsername(username)).thenReturn(Optional.of(testUser));
    UserCreateRequest userCreateRequest = new UserCreateRequest(username, password);
    ResponseEntity<ApiResponse> responseEntity = userController.create(userCreateRequest);
    assertEquals(HttpStatus.CONFLICT, responseEntity.getStatusCode());
    assertEquals(
        new ErrorResponse("User with this username already exists"), responseEntity.getBody());
  }

  @Test
  void failCreateUserFailSaveUser() {
    testUser.setUserId(null);
    testUser.setAdmin(null);
    testUser.setCreatedAt(null);

    when(passwordEncoder.encode(password)).thenReturn(password);
    when(userService.findByUsername(username)).thenReturn(Optional.empty());

    UserCreateRequest userCreateRequest = new UserCreateRequest(username, password);
    ResponseEntity<ApiResponse> responseEntity = userController.create(userCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
    verify(userService).save(testUser);
  }

  @Test
  void successCreateUser() {
    when(passwordEncoder.encode(password)).thenReturn(password);
    when(userService.findByUsername(username))
        .thenReturn(Optional.empty())
        .thenReturn(Optional.of(testUser));

    UserCreateRequest userCreateRequest = new UserCreateRequest(username, password);
    ResponseEntity<ApiResponse> responseEntity = userController.create(userCreateRequest);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        new UserResponse(
            testUser.getUserId(),
            testUser.getUsername(),
            testUser.getAdmin(),
            testUser.getCreatedAt()),
        responseEntity.getBody());

    User saveUser = User.builder().username(username).password(password).build();
    verify(userService).save(saveUser);
  }

  @Test
  void failDeleteUserNoUserId() {
    ResponseEntity<ApiResponse> responseEntity = userController.deleteUser(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failDeleteUserNoUserFound() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = userController.deleteUser(userId);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void successDeleteUser() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.of(testUser));
    ResponseEntity<ApiResponse> responseEntity = userController.deleteUser(userId);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(userService).delete(testUser);
  }

  @Test
  void failUserPasswordEmptyUserId() {
    ResponseEntity<ApiResponse> responseEntity = userController.setPassword(null, null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failUserPasswordEmptyBody() {
    ResponseEntity<ApiResponse> responseEntity = userController.setPassword(userId, null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid password"), responseEntity.getBody());
  }

  @Test
  void failUserPasswordEmptyPassword() {
    PasswordChangeRequest passwordChangeRequest = new PasswordChangeRequest(null);
    ResponseEntity<ApiResponse> responseEntity =
        userController.setPassword(userId, passwordChangeRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid password"), responseEntity.getBody());
  }

  @Test
  void failUserPasswordNoUserFound() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.empty());

    PasswordChangeRequest passwordChangeRequest = new PasswordChangeRequest(password);
    ResponseEntity<ApiResponse> responseEntity =
        userController.setPassword(userId, passwordChangeRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void successUserPassword() {
    when(userService.findByUserId(userId.toString())).thenReturn(Optional.of(testUser));
    when(passwordEncoder.encode(password)).thenReturn(password);

    PasswordChangeRequest passwordChangeRequest = new PasswordChangeRequest(password);
    ResponseEntity<ApiResponse> responseEntity =
        userController.setPassword(userId, passwordChangeRequest);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());

    verify(userService).save(testUser);
  }
}

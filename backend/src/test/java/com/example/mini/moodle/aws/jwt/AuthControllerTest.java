package com.example.mini.moodle.aws.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.jwt.dto.request.LoginRequest;
import com.example.mini.moodle.aws.jwt.dto.response.TokenResponse;
import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

  private final String username = UUID.randomUUID().toString();
  private final String password = UUID.randomUUID().toString();
  @Mock private AuthenticationManager authenticationManager;
  @Mock private Authentication authentication;
  @Mock private JwtUtil jwtUtil;
  @Mock private UserService userService;
  @InjectMocks private AuthController authController;
  private LoginRequest loginRequest = new LoginRequest(username, password);

  @Test
  void successLogin() {
    UserDetails testUserDetails =
        new org.springframework.security.core.userdetails.User(
            username, password, Collections.emptyList());
    String token = jwtUtil.generateToken(username);

    when(authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.username(), loginRequest.password())))
        .thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(testUserDetails);
    when(jwtUtil.generateToken(username)).thenReturn(token);

    ResponseEntity<ApiResponse> responseEntity = authController.login(loginRequest);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(new TokenResponse(token), responseEntity.getBody());
  }

  @Test
  void loginNullRequest() {
    ResponseEntity<ApiResponse> responseEntity = authController.login(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Invalid request"), responseEntity.getBody());
  }

  @Test
  void loginMissingUsernameRequest() {
    loginRequest = new LoginRequest(null, password);
    ResponseEntity<ApiResponse> responseEntity = authController.login(loginRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Invalid request"), responseEntity.getBody());
  }

  @Test
  void loginMissingPasswordRequest() {
    loginRequest = new LoginRequest(username, null);
    ResponseEntity<ApiResponse> responseEntity = authController.login(loginRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Invalid request"), responseEntity.getBody());
  }

  @Test
  void loginNoUserFound() {
    when(authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.username(), loginRequest.password())))
        .thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(null);
    ResponseEntity<ApiResponse> responseEntity = authController.login(loginRequest);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Invalid username or password"), responseEntity.getBody());
  }

  @Test
  void meNoUserFound() {
    String authorization = UUID.randomUUID().toString();
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.empty());

    ResponseEntity<ApiResponse> responseEntity = authController.me(authorization);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Missing or invalid token"), responseEntity.getBody());
  }

  @Test
  void meUserFound() {
    User user =
        User.builder()
            .userId(UUID.randomUUID())
            .admin(Boolean.FALSE)
            .createdAt(Instant.now())
            .build();

    String authorization = UUID.randomUUID().toString();
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(user));

    ResponseEntity<ApiResponse> responseEntity = authController.me(authorization);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        new UserResponse(
            user.getUserId(), user.getUsername(), user.getAdmin(), user.getCreatedAt()),
        responseEntity.getBody());
  }
}

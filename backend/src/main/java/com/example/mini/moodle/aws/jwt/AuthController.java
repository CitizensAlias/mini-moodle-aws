package com.example.mini.moodle.aws.jwt;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.jwt.dto.request.LoginRequest;
import com.example.mini.moodle.aws.jwt.dto.response.TokenResponse;
import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import com.example.mini.moodle.aws.user.models.User;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for handling authentication-related requests. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;

  /**
   * Creates an {@code AuthController} with the services required for authentication.
   *
   * @param userService the service used to manage user data
   * @param authenticationManager the manager used to authenticate users
   * @param jwtUtil the utility used to create and manage JWTs
   */
  public AuthController(
      UserService userService, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
    this.userService = userService;
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
  }

  /**
   * Authenticates a user using the supplied login credentials.
   *
   * @param loginRequest the login request containing the user's credentials
   * @return a response containing the authentication result
   */
  @PostMapping("/login")
  public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest) {
    if (ObjectUtils.isEmpty(loginRequest)
        || ObjectUtils.isEmpty(loginRequest.username())
        || ObjectUtils.isEmpty(loginRequest.password())) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request"));
    }

    Authentication authentication =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.username(), loginRequest.password()));

    UserDetails user = (UserDetails) authentication.getPrincipal();
    if (user == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("Invalid username or password"));
    }

    String token = jwtUtil.generateToken(user.getUsername());
    return ResponseEntity.ok(new TokenResponse(token));
  }

  /**
   * Retrieves the user identified by the JWT in the authorization header.
   *
   * @param authorization the authorization header containing the JWT
   * @return a response containing the authenticated user's details
   */
  @GetMapping("/me")
  public ResponseEntity<ApiResponse> me(@RequestHeader("Authorization") String authorization) {
    Optional<User> userOptional = userService.findUserByAuthorization(authorization);
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("Missing or invalid token"));
    } else {
      User user = userOptional.get();
      return ResponseEntity.ok(
          new UserResponse(
              user.getUserId(), user.getUsername(), user.getAdmin(), user.getCreatedAt()));
    }
  }
}

package com.example.mini.moodle.aws.jwt;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.jwt.dto.LoginRequest;
import com.example.mini.moodle.aws.jwt.dto.MessageResponse;
import com.example.mini.moodle.aws.jwt.dto.TokenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for handling authentication-related requests. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;

  public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
  }

  /**
   * Authenticates a user using the supplied login credentials.
   *
   * @param request the login request containing the user's credentials
   * @return a response containing the authentication result
   */
  @PostMapping("/login")
  public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
    if (ObjectUtils.isEmpty(request)
        || ObjectUtils.isEmpty(request.username())
        || ObjectUtils.isEmpty(request.password())) {
      return ResponseEntity.badRequest().body(new MessageResponse("Invalid request"));
    }

    Authentication authentication =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

    UserDetails user = (UserDetails) authentication.getPrincipal();
    if (user == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new MessageResponse("Invalid username or password"));
    }

    String token = jwtUtil.generateToken(user.getUsername());
    return ResponseEntity.ok(new TokenResponse(token));
  }
}

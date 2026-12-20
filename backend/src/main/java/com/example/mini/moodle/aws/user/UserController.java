package com.example.mini.moodle.aws.user;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.jwt.dto.request.PasswordChangeRequest;
import com.example.mini.moodle.aws.user.dto.request.UserCreateRequest;
import com.example.mini.moodle.aws.user.dto.response.UserListResponse;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import com.example.mini.moodle.aws.user.models.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for handling user requests. */
@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;
  private final PasswordEncoder passwordEncoder;

  public UserController(UserService userService, PasswordEncoder passwordEncoder) {
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Changes the password for the authenticated user.
   *
   * @param authorization the authorization header for the request
   * @param passwordChangeRequest the password change details
   * @return a response containing the result of the password change
   */
  @PostMapping("/me/password")
  public ResponseEntity<ApiResponse> mePassword(
      @RequestHeader("Authorization") String authorization,
      @RequestBody PasswordChangeRequest passwordChangeRequest) {
    Optional<User> userOptional = userService.findUserByAuthorization(authorization);
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("Missing or invalid token"));
    }

    if (ObjectUtils.isEmpty(passwordChangeRequest)
        || ObjectUtils.isEmpty(passwordChangeRequest.newPassword())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid password"));
    }

    User user = userOptional.get();
    user.setPassword(passwordEncoder.encode(passwordChangeRequest.newPassword()));
    userService.save(user);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Retrieves the list of users.
   *
   * @return a response containing the users
   */
  @GetMapping("/all")
  public ResponseEntity<UserListResponse> all() {
    List<User> users = userService.findAll();
    List<UserResponse> userResponses =
        users.stream()
            .map(user ->
                new UserResponse(
                    user.getUserId(), user.getUsername(), user.getAdmin(), user.getCreatedAt()))
            .toList();
    return ResponseEntity.ok().body(new UserListResponse(userResponses));
  }

  /**
   * Retrieves a user by their ID.
   *
   * @param userId the ID of the user to retrieve
   * @return a response containing the user details
   */
  @GetMapping("/{userId}")
  public ResponseEntity<ApiResponse> getUser(@PathVariable UUID userId) {
    if (ObjectUtils.isEmpty(userId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    Optional<User> userOptional = userService.findByUserId(userId);
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("User not found"));
    }

    User user = userOptional.get();
    return ResponseEntity.ok()
        .body(
            new UserResponse(
                user.getUserId(), user.getUsername(), user.getAdmin(), user.getCreatedAt()));
  }

  /**
   * Creates a user.
   *
   * @param userCreateRequest the details of the user to create
   * @return a response containing the result of the operation
   */
  @PostMapping("/")
  public ResponseEntity<ApiResponse> create(@RequestBody UserCreateRequest userCreateRequest) {
    if (ObjectUtils.isEmpty(userCreateRequest)
        || ObjectUtils.isEmpty(userCreateRequest.username())
        || ObjectUtils.isEmpty(userCreateRequest.temporaryPassword())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    Optional<User> userExists = userService.findByUsername(userCreateRequest.username());
    if (userExists.isPresent()) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
          .body(new ErrorResponse("User with this username already exists"));
    }

    User user =
        User.builder()
            .username(userCreateRequest.username())
            .password(passwordEncoder.encode(userCreateRequest.temporaryPassword()))
            .build();
    userService.save(user);
    Optional<User> savedUser = userService.findByUsername(userCreateRequest.username());

    if (savedUser.isEmpty()) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    user = savedUser.get();
    return ResponseEntity.ok()
        .body(
            new UserResponse(
                user.getUserId(), user.getUsername(), user.getAdmin(), user.getCreatedAt()));
  }

  /**
   * Deletes a user by their ID.
   *
   * @param userId the ID of the user to delete
   * @return a response containing the result of the deletion
   */
  @DeleteMapping("/{userId}")
  public ResponseEntity<ApiResponse> deleteUser(@PathVariable UUID userId) {
    if (ObjectUtils.isEmpty(userId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    Optional<User> userOptional = userService.findByUserId(userId);
    if (userOptional.isEmpty()) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    userService.delete(userOptional.get());
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Sets the password for the specified user.
   *
   * @param userId the ID of the user whose password is being set
   * @param passwordChangeRequest the password change details
   * @return a response containing the result of the operation
   */
  @PutMapping("/{userId}/password")
  public ResponseEntity<ApiResponse> setPassword(
      @PathVariable UUID userId, @RequestBody PasswordChangeRequest passwordChangeRequest) {
    if (ObjectUtils.isEmpty(userId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    if (ObjectUtils.isEmpty(passwordChangeRequest)
        || ObjectUtils.isEmpty(passwordChangeRequest.newPassword())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid password"));
    }

    Optional<User> userOptional = userService.findByUserId(userId);
    if (userOptional.isEmpty()) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    User user = userOptional.get();
    user.setPassword(passwordEncoder.encode(passwordChangeRequest.newPassword()));
    userService.save(user);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}

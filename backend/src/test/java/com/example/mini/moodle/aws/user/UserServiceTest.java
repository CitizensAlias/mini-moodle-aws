package com.example.mini.moodle.aws.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.jwt.JwtUtil;
import com.example.mini.moodle.aws.user.models.User;
import jakarta.validation.ValidationException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

  @Mock private UserRepository userRepository;
  @Mock private JwtUtil jwtUtil;

  @InjectMocks private UserService userService;

  private User testUser;
  private User savedUser;

  @BeforeEach
  void setup() {
    testUser =
        User.builder()
            .username("")
            .password(UUID.randomUUID().toString())
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();

    savedUser =
        User.builder()
            .userId(UUID.randomUUID())
            .username("")
            .password(UUID.randomUUID().toString())
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();
  }

  @Test
  void saveUser() {
    testUser.setUsername("saveUserAndFindByUsername");
    userService.save(testUser);
    verify(userRepository).save(testUser);
  }

  @Test
  void updateUser() {
    testUser.setUserId(UUID.randomUUID());
    testUser.setUsername("saveUserAndFindByUsername");
    userService.save(testUser);
    verify(userRepository).update(testUser);
  }

  @Test
  void saveNullUser() {
    assertThatThrownBy(() -> userService.save(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void saveUserWithoutUsername() {
    assertThatThrownBy(() -> userService.save(testUser)).isInstanceOf(ValidationException.class);
  }

  @Test
  void saveUserWithoutPassword() {
    testUser.setUsername("saveUserWithoutPassword");
    testUser.setPassword("");
    assertThatThrownBy(() -> userService.save(testUser)).isInstanceOf(ValidationException.class);
  }

  @Test
  void saveUserWithNullAdmin() {
    testUser.setUsername("saveUserWithNullAdminAndFindByUsername");
    testUser.setAdmin(null);

    userService.save(testUser);

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(captor.capture());
    assertNotNull(captor.getValue().getAdmin());
  }

  @Test
  void saveUserWithNullCreateAt() {
    testUser.setUsername("saveUserWithNullCreateAt");
    testUser.setAdmin(Boolean.FALSE);
    testUser.setCreatedAt(null);

    userService.save(testUser);

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(captor.capture());
    assertNotNull(captor.getValue().getCreatedAt());
  }

  @Test
  void findUserByUsername() {
    savedUser.setUsername("saveUserByUsername");
    when(userRepository.findByUsername("saveUserByUsername"))
        .thenReturn(Optional.ofNullable(savedUser));
    assertThat(userService.findByUsername("saveUserByUsername")).isPresent();
    verify(userRepository).findByUsername("saveUserByUsername");
  }

  @Test
  void findsEmptyByNullUsername() {
    assertEquals(Optional.empty(), userService.findByUsername(null));
  }

  @Test
  void findsEmptyByEmptyUsername() {
    assertEquals(Optional.empty(), userService.findByUsername(""));
  }

  @Test
  void findUserByUserId() {
    testUser.setUsername("saveUserByUserId");
    testUser.setUserId(UUID.randomUUID());

    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.ofNullable(testUser));
    assertThat(userService.findByUserId(testUser.getUserId())).isPresent();
    verify(userRepository).findByUserId(testUser.getUserId());
  }

  @Test
  void findsEmptyForUnknownUser() {
    assertThat(userService.findByUsername("unknown")).isEmpty();
  }

  @Test
  void findsEmptyByNullUserId() {
    assertEquals(Optional.empty(), userService.findByUserId(null));
  }

  @Test
  void findsEmptyForUnknownUserId() {
    assertThat(userService.findByUserId(UUID.randomUUID())).isEmpty();
  }

  @Test
  void findAll() {
    userService.findAll();
    verify(userRepository).findAll();
  }

  @Test
  void deleteUserById() {
    testUser.setUserId(UUID.randomUUID());
    testUser.setAdmin(Boolean.FALSE);
    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.ofNullable(testUser));
    assertThat(userService.delete(testUser)).isTrue();
    verify(userRepository).delete(testUser);
  }

  @Test
  void doesNotDeleteAdminUserAI() {
    testUser.setUserId(UUID.randomUUID());
    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.of(testUser));

    assertThat(userService.delete(testUser)).isFalse();
    verify(userRepository, org.mockito.Mockito.never()).delete(testUser);
  }

  @Test
  void deleteNullUser() {
    assertThatThrownBy(() -> userService.delete(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteUserWithoutUserId() {
    assertThatThrownBy(() -> userService.delete(testUser)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteUserWithNoExistingUser() {
    testUser.setUserId(UUID.randomUUID());
    assertThat(userService.delete(testUser)).isFalse();
  }

  @Test
  void deleteAll() {
    userService.deleteAll();
    verify(userRepository).deleteAll();
  }

  @Test
  void findUserByAuthorization() {
    String username = "findUserByAuthorization";
    savedUser.setUsername(username);
    when(userRepository.findByUsername(username)).thenReturn(Optional.ofNullable(savedUser));

    String token = UUID.randomUUID().toString();
    when(jwtUtil.extractToken(token)).thenReturn(token);
    when(jwtUtil.extractUsername(token)).thenReturn(username);

    assertThat(userService.findUserByAuthorization(token)).isPresent();
    verify(userRepository).findByUsername(username);
  }

  @Test
  void findsEmptyByNullAuthorization() {
    assertEquals(Optional.empty(), userService.findUserByAuthorization(null));
  }

  @Test
  void findsEmptyByEmptyAuthorization() {
    assertEquals(Optional.empty(), userService.findUserByAuthorization(""));
  }
}

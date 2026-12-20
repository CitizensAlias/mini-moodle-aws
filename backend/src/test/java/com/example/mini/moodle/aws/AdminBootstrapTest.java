package com.example.mini.moodle.aws;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class AdminBootstrapTest {

  @Mock private UserService userService;
  @Mock private PasswordEncoder passwordEncoder;

  private AdminBootstrap adminBootstrap;
  private DefaultApplicationArguments defaultApplicationArguments;

  @BeforeEach
  void setup() {
    adminBootstrap = new AdminBootstrap(userService, passwordEncoder);
    defaultApplicationArguments = new DefaultApplicationArguments();
  }

  @Test
  void createAdminAccount() {
    adminBootstrap.run(defaultApplicationArguments);
    verify(userService).findAll();
    verify(userService).save(any());
  }

  @Test
  void anAccountAlreadyExists() {
    User testUser =
        User.builder()
            .username("")
            .password("test")
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();

    when(userService.findAll()).thenReturn(List.of(testUser));
    adminBootstrap.run(defaultApplicationArguments);
    verify(userService).findAll();
    verify(userService, never()).save(any());
  }
}

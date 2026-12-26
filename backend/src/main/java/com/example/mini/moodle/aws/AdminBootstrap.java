package com.example.mini.moodle.aws;

import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.models.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

/**
 * Creates an admin account if the property is enabled at startup of the application and no user
 * exists before.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.admin.enabled", havingValue = "true")
public class AdminBootstrap implements ApplicationRunner {

  private final UserService userService;
  private final PasswordEncoder passwordEncoder;

  @Value("${app.admin.username}")
  private String username;

  @Value("${app.admin.password}")
  private String password;

  public AdminBootstrap(UserService userService, PasswordEncoder passwordEncoder) {
    this.userService = userService;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (!CollectionUtils.isEmpty(userService.findAll())) {
      return;
    }

    userService.save(
        User.builder()
            .username(username)
            .password(passwordEncoder.encode(password))
            .admin(Boolean.TRUE)
            .build());
  }
}

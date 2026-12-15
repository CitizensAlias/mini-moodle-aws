package com.example.mini.moodle.aws.jwt;

import com.example.mini.moodle.aws.user.User;
import com.example.mini.moodle.aws.user.UserRepository;
import java.util.Collections;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "UserRepository is a custom implementation from this software.")
  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new org.springframework.security.core.userdetails.User(
        user.getUsername(), user.getPassword(), Collections.emptyList());
  }
}

package com.example.mini.moodle.aws.jwt;

import com.example.mini.moodle.aws.user.User;
import com.example.mini.moodle.aws.user.UserRepository;
import java.util.List;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** Loads user-specific data for Spring Security authentication. */
@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "UserRepository is a custom implementation from this software.")
  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /**
   * Loads the user details associated with the supplied username.
   *
   * @param username the username used to locate the user
   * @return the user's details for authentication and authorization
   * @throws UsernameNotFoundException if no user exists with the supplied username
   */
  @Override
  public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    List<SimpleGrantedAuthority> authorities =
        Boolean.TRUE.equals(user.getAdmin())
            ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            : List.of(new SimpleGrantedAuthority("ROLE_USER"));

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(), user.getPassword(), authorities);
  }
}

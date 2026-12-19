package com.example.mini.moodle.aws.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Authenticates requests that include a valid JWT in the {@code Authorization} header.
 *
 * <p>If the header contains a bearer token, this filter extracts the username, loads the
 * corresponding user details, and validates the token. On successful validation, it stores an
 * authentication object in the {@link SecurityContextHolder}. Requests without a bearer token
 * continue through the filter chain without authentication being set by this filter.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  private final CustomUserDetailsService userDetailsService;

  public JwtFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
    this.jwtUtil = jwtUtil;
    this.userDetailsService = userDetailsService;
  }

  /**
   * Processes the request's bearer token and, if valid, sets the authenticated user in the security
   * context before continuing the filter chain.
   *
   * <p>If the authorization header is absent or does not use the {@code Bearer} scheme, the request
   * continues without token processing. If token processing throws a {@link RuntimeException}, the
   * security context is cleared and the request still continues through the chain.
   *
   * @param request the incoming HTTP request
   * @param response the HTTP response
   * @param filterChain the remaining filters in the chain
   * @throws ServletException if a downstream filter or servlet throws a servlet-related exception
   * @throws IOException if a downstream filter or servlet encounters an I/O error
   */
  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

    if (authorization == null || !authorization.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    String token = authorization.substring(7).trim();

    try {
      String username = jwtUtil.extractUsername(token);

      if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (jwtUtil.validateToken(token, userDetails.getUsername())) {
          var authentication =
              new UsernamePasswordAuthenticationToken(
                  userDetails, null, userDetails.getAuthorities());

          authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

          SecurityContextHolder.getContext().setAuthentication(authentication);
        }
      }
    } catch (RuntimeException unused) {
      SecurityContextHolder.clearContext();
    }

    filterChain.doFilter(request, response);
  }
}

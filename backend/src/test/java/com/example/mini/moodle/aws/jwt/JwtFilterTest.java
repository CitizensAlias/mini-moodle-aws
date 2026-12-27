package com.example.mini.moodle.aws.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

  private final String username = "alice";
  private final String validToken = "valid-token";
  private final String invalidToken = "invalid-token";
  private final String brokenToken = "broken-token";

  @Mock private JwtUtil jwtUtil;

  @Mock private CustomUserDetailsService userDetailsService;

  @InjectMocks private JwtFilter filter;

  private UserDetails userDetails;

  @BeforeEach
  void setUpAI() {
    userDetails =
        User.withUsername(username).password("unused").authorities(Collections.emptyList()).build();
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDownAI() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void continuesWithoutAuthorizationHeaderAI() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertNotNull(chain.getRequest());
    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verifyNoInteractions(jwtUtil, userDetailsService);
  }

  @Test
  void continuesWhenAuthorizationHeaderIsNotBearerAI() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HttpHeaders.AUTHORIZATION, "Basic abc");
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertNotNull(chain.getRequest());
    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verifyNoInteractions(jwtUtil, userDetailsService);
  }

  @Test
  void authenticatesRequestWithValidTokenAI() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + validToken);
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    when(jwtUtil.extractUsername(validToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtUtil.validateToken(validToken, username)).thenReturn(true);

    filter.doFilter(request, response, chain);

    assertNotNull(chain.getRequest());

    UsernamePasswordAuthenticationToken authentication =
        assertInstanceOf(
            UsernamePasswordAuthenticationToken.class,
            SecurityContextHolder.getContext().getAuthentication());

    assertEquals(username, authentication.getName());
    assertEquals(userDetails, authentication.getPrincipal());
  }

  @Test
  void doesNotAuthenticateWhenTokenIsInvalidAI() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + invalidToken);
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    when(jwtUtil.extractUsername(invalidToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtUtil.validateToken(invalidToken, username)).thenReturn(false);

    filter.doFilter(request, response, chain);

    assertNotNull(chain.getRequest());
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  @Test
  void clearsContextAndContinuesWhenTokenProcessingThrowsAI() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + brokenToken);
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken("existing", null));

    when(jwtUtil.extractUsername(brokenToken))
        .thenThrow(new IllegalArgumentException("Invalid token"));

    filter.doFilter(request, response, chain);

    assertNotNull(chain.getRequest());
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }
}

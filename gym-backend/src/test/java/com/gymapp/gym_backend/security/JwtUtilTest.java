package com.gymapp.gym_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // @Value fields aren't populated without a Spring context — set manually
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-key-must-be-at-least-256-bits-long-for-hs256");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600000L);
    }

    @Test
    void generateToken_thenValidateToken_returnsOriginalEmailAndRole() {
        String token = jwtUtil.generateToken("user@example.com", "MEMBER");

        Jws<Claims> parsed = jwtUtil.validateToken(token);

        assertThat(parsed.getBody().getSubject()).isEqualTo("user@example.com");
        assertThat(parsed.getBody().get("role", String.class)).isEqualTo("MEMBER");
    }

    @Test
    void validateToken_throwsException_whenTokenIsExpired() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L); // already expired

        String token = jwtUtil.generateToken("user@example.com", "MEMBER");

        assertThatThrownBy(() ->
                jwtUtil.validateToken(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void validateToken_throwsException_whenSignedWithDifferentSecret() {
        String token = jwtUtil.generateToken("user@example.com", "MEMBER");

        JwtUtil differentUtil = new JwtUtil();
        ReflectionTestUtils.setField(differentUtil, "secret", "a-completely-different-secret-key-also-256-bits-long!!");
        ReflectionTestUtils.setField(differentUtil, "expiration", 3600000L);

        assertThatThrownBy(() ->
                differentUtil.validateToken(token))
                .isInstanceOf(SignatureException.class);
    }
}

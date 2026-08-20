package com.zellepayment.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    public void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret",
                "9a6747f3b97856bc6142f6da544321715f12e22630f80a03a49505a373d4f02f9a6747f3b97856bc6142f6da544321715f12e22630f80a03a49505a373d4f02f");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", 3600000L);
    }

    @Test
    @DisplayName("Generate and validate JWT token successfully")
    public void generateAndValidateToken_success() {
        String token = jwtTokenProvider.generateTokenFromUser(1, "test@example.com", "Test User");

        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("test@example.com", jwtTokenProvider.getUsernameFromJWT(token));
    }

    @Test
    @DisplayName("Validate invalid JWT token returns false")
    public void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.jwt.token"));
    }
}

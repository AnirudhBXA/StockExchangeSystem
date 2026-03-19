package com.example.stockmarket.configuration;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SecurityException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();

    @Test
    void shouldGenerateTokenForGivenUser() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldGenerateTokenWithCorrectUsernameAsSubject() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);
        String extractedUsername = jwtUtil.extractUsername(token);

        assertEquals("anirudh", extractedUsername);
    }

    @Test
    void shouldExtractUsernameFromGeneratedToken() {
        UserDetails userDetails = new User("john", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);

        assertEquals("john", jwtUtil.extractUsername(token));
    }

    @Test
    void shouldReturnTrueWhenTokenIsValidForSameUser() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);

        assertTrue(jwtUtil.isTokenValid(token, userDetails));
    }

    @Test
    void shouldReturnFalseWhenTokenUsernameDoesNotMatchUser() {
        UserDetails tokenOwner = new User("anirudh", "password", java.util.Collections.emptyList());
        UserDetails differentUser = new User("john", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(tokenOwner);

        assertFalse(jwtUtil.isTokenValid(token, differentUser));
    }

    @Test
    void shouldReturnTrueForNonExpiredGeneratedToken() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);

        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    void shouldThrowExceptionForMalformedTokenWhileExtractingUsername() {
        String malformedToken = "this.is.not.a.valid.jwt";

        assertThrows(Exception.class, () -> jwtUtil.extractUsername(malformedToken));
    }

    @Test
    void shouldThrowExceptionForMalformedTokenWhileValidating() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());
        String malformedToken = "this.is.not.a.valid.jwt";

        assertThrows(Exception.class, () -> jwtUtil.isTokenValid(malformedToken, userDetails));
    }

    @Test
    void shouldGenerateDifferentTokensForDifferentUsers() {
        UserDetails user1 = new User("anirudh", "password", java.util.Collections.emptyList());
        UserDetails user2 = new User("john", "password", java.util.Collections.emptyList());

        String token1 = jwtUtil.generateJwtToken(user1);
        String token2 = jwtUtil.generateJwtToken(user2);

        assertNotEquals(token1, token2);
    }

    @Test
    void shouldGenerateNonNullNonEmptyToken() {
        UserDetails userDetails = new User("anirudh", "password", java.util.Collections.emptyList());

        String token = jwtUtil.generateJwtToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }
}
package com.oleksandr.financeplatform.security;

import com.oleksandr.financeplatform.entity.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {
    @Test
    void rejectsInvalidSecretsAtConstruction() {
        for (String secret : new String[]{"", "short", " ".repeat(40)}) {
            assertThatThrownBy(() -> new JwtService(secret)).isInstanceOf(IllegalStateException.class);
        }
    }

    @Test
    void signsAndVerifiesTokensAndRejectsAnotherKey() {
        var service = new JwtService("test-signing-secret-with-at-least-32-bytes");
        var user = new User();
        user.setEmail("user@example.com");
        String token = service.generateToken(user);
        assertThat(service.isTokenValid(token, user.getEmail())).isTrue();
        assertThat(service.isTokenValid(token, "other@example.com")).isFalse();
        var other = new JwtService("different-signing-secret-with-at-least-32-bytes");
        assertThatThrownBy(() -> other.extractEmail(token)).isInstanceOf(JwtException.class);
    }
}

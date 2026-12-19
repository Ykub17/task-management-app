package mate.academy.taskmanagement.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JwtUtilTest {
    private static final String SECRET = "test-secret-test-secret-test-secret-123456";
    private static final String EMAIL = "test@example.com";

    @Test
    void generateToken_validToken_containsUsername() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000L);

        String token = jwtUtil.generateToken(EMAIL);

        assertThat(jwtUtil.isValidToken(token)).isTrue();
        assertThat(jwtUtil.getUsername(token)).isEqualTo(EMAIL);
    }

    @Test
    void isValidToken_garbageToken_returnsFalse() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000L);

        assertThat(jwtUtil.isValidToken("not-a-token")).isFalse();
    }

    @Test
    void isValidToken_expiredToken_returnsFalse() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, -1_000L);

        String token = jwtUtil.generateToken(EMAIL);

        assertThat(jwtUtil.isValidToken(token)).isFalse();
    }

    @Test
    void isValidToken_tokenSignedWithOtherSecret_returnsFalse() {
        JwtUtil other = new JwtUtil("another-secret-another-secret-another-123", 60_000L);
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000L);

        assertThat(jwtUtil.isValidToken(other.generateToken(EMAIL))).isFalse();
    }
}

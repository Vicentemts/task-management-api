package cl.vicente.tasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.vicente.tasks.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "a-sufficiently-long-test-secret-for-hmac-256-keys";

    private final JwtService jwtService = new JwtService(SECRET, 60);

    @Test
    void generatesATokenFromWhichTheEmailCanBeRead() {
        String token = jwtService.generateToken("vicente@correo.cl");

        assertThat(jwtService.extractEmail(token)).isEqualTo("vicente@correo.cl");
    }

    @Test
    void rejectsATokenSignedWithADifferentKey() {
        JwtService other = new JwtService("another-distinct-key-also-long-enough-for-hmac-256", 60);
        String token = other.generateToken("vicente@correo.cl");

        assertThatThrownBy(() -> jwtService.extractEmail(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsAnExpiredToken() {
        JwtService expired = new JwtService(SECRET, -1);
        String token = expired.generateToken("vicente@correo.cl");

        assertThatThrownBy(() -> jwtService.extractEmail(token)).isInstanceOf(JwtException.class);
    }
}

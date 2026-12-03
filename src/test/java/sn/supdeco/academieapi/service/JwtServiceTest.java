package sn.supdeco.academieapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import sn.supdeco.academieapi.config.JwtConfig;
import sn.supdeco.academieapi.config.JwtProperties;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties(
                "CleSecreteDeTestTresLonguePourHmacSha256Supdeco2026!",
                3600
        );
        JwtConfig config = new JwtConfig(props);
        this.jwtDecoder = config.jwtDecoder();
        this.jwtService = new JwtService(config.jwtEncoder(), props);
    }

    @Test
    void jetonValideRendBonSujetEtBonsRoles() {
        var auth = new UsernamePasswordAuthenticationToken(
                "admin",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String token = jwtService.genererToken(auth);
        Jwt decoded = jwtDecoder.decode(token);

        assertEquals("admin", decoded.getSubject());
        assertEquals(List.of("ADMIN"), decoded.getClaimAsStringList("roles"));
    }

    @Test
    void jetonAltereLeveJwtException() {
        var auth = new UsernamePasswordAuthenticationToken(
                "admin",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String token = jwtService.genererToken(auth);
        String tokenAltere = token.substring(0, token.length() - 2) + "XX";

        assertThrows(JwtException.class, () -> jwtDecoder.decode(tokenAltere));
    }

    @Test
    void jetonExpireDepuisPlusDe60SecondesLeveJwtException() {
        var auth = new UsernamePasswordAuthenticationToken(
                "admin",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String tokenExpire = jwtService.genererToken(auth, Instant.now().minusSeconds(120), 55);

        assertThrows(JwtException.class, () -> jwtDecoder.decode(tokenExpire));
    }
}

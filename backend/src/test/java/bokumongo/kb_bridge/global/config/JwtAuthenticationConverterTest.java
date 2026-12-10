package bokumongo.kb_bridge.global.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT 권한 변환 단위 테스트
 */
class JwtAuthenticationConverterTest {

    private JwtAuthenticationConverter converter;

    @BeforeEach
    void setUp() {
        converter = new SecurityConfig().jwtAuthenticationConverter();
    }

    @Test
    @DisplayName("조사자 역할을 Spring Security 권한으로 변환")
    void convert_investigator() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject(UUID.randomUUID().toString())
                .claim("role", "INVESTIGATOR")
                .build();

        AbstractAuthenticationToken authentication =
                converter.convert(jwt);

        assertNotNull(authentication);

        assertTrue(authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_INVESTIGATOR"::equals));
    }

    @Test
    @DisplayName("역할 정보가 없는 JWT는 권한을 부여하지 않음")
    void convert_withoutRole() {

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject(UUID.randomUUID().toString())
                .build();

        AbstractAuthenticationToken authentication =
                converter.convert(jwt);

        assertNotNull(authentication);

        // 사용자 역할 권한이 부여되지 않았는지 검증
        assertFalse(authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.startsWith("ROLE_"))
        );
    }

    @Test
    @DisplayName("JWT의 UUID를 인증 객체의 사용자 식별자로 사용")
    void convert_subject() {

        String investigatorId = UUID.randomUUID().toString();

        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "HS256")
                .subject(investigatorId)
                .claim("role", "INVESTIGATOR")
                .build();

        AbstractAuthenticationToken authentication =
                converter.convert(jwt);

        assertNotNull(authentication);
        assertEquals(investigatorId, authentication.getName());
    }
}
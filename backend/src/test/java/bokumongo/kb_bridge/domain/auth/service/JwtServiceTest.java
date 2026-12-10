package bokumongo.kb_bridge.domain.auth.service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;


/**
 * JWT 발급 및 검증 테스트
 */
class JwtServiceTest {

    private static final String ISSUER = "pihae-itda";
    private static final long EXPIRATION = 3600;
    private static final String ROLE = "INVESTIGATOR";

    private JwtService jwtService;
    private JwtEncoder jwtEncoder;
    private JwtDecoder jwtDecoder;
    private UUID investigatorId;

    @BeforeEach
    void setUp() {

        // 테스트 전용 비밀키 생성
        SecretKey secretKey = generateSecretKey();

        // JWT 발급 객체 생성
        jwtEncoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey)
        );

        // JWT 검증 객체 생성
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(ISSUER)
        );

        jwtDecoder = decoder;

        // 테스트 대상 서비스 생성
        jwtService = new JwtService(
                jwtEncoder, ISSUER, EXPIRATION
        );

        investigatorId = UUID.randomUUID();
    }

    @Test
    @DisplayName("JWT 발급 성공")
    void generateAccessToken_success() {

        String token = jwtService.generateAccessToken(
                investigatorId, ROLE
        );

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    @DisplayName("JWT 조사자 UUID 검증")
    void validateSubject_success() {

        Jwt jwt = generateAndDecode();

        assertEquals(
                investigatorId.toString(),
                jwt.getSubject()
        );
    }

    @Test
    @DisplayName("JWT 사용자 권한 검증")
    void validateRole_success() {

        Jwt jwt = generateAndDecode();

        assertEquals(ROLE, jwt.getClaimAsString("role"));
    }

    @Test
    @DisplayName("JWT 발급자 검증")
    void validateIssuer_success() {

        Jwt jwt = generateAndDecode();

        assertEquals(ISSUER, jwt.getClaimAsString("iss"));
    }

    @Test
    @DisplayName("JWT 유효기간 3600초 검증")
    void validateExpiration_success() {

        Jwt jwt = generateAndDecode();

        assertNotNull(jwt.getIssuedAt());
        assertNotNull(jwt.getExpiresAt());

        assertEquals(
                EXPIRATION,
                jwt.getExpiresAt().getEpochSecond()
                        - jwt.getIssuedAt().getEpochSecond()
        );
    }

    @Test
    @DisplayName("만료된 JWT 검증 실패")
    void validateExpiredToken_fail() {

        Instant now = Instant.now();
        
        // 1. JWT Header 구성
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // 2. 과거에 발급되어 이미 만료된 PayLoad 구성
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(investigatorId.toString())
                .issuedAt(now.minusSeconds(EXPIRATION + 60))
                .expiresAt(now.minusSeconds(60))
                .claim("role", ROLE)
                .build();

        // 3. JWT 서명 및 발급
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );


    }

    @Test
    @DisplayName("변조된 JWT 검증 실패")
    void validateTamperedToken_fail() {

        String token = jwtService.generateAccessToken(
                investigatorId, ROLE
        );

        String[] parts = token.split("\\.");

        // 서명의 첫 번째 문자 변경
        String signature = parts[2];
        char replacement = signature.charAt(0) == 'A' ? 'B' : 'A';

        String tamperedToken = parts[0] + "."
                + parts[1] + "."
                + replacement + signature.substring(1);

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(tamperedToken)
        );
    }

    @Test
    @DisplayName("다른 비밀키로 서명된 JWT 검증 실패")
    void validateDifferentSecretKey_fail() {

        JwtEncoder differentEncoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(generateSecretKey())
        );

        JwtService differentJwtService = new JwtService(
                differentEncoder, ISSUER, EXPIRATION
        );

        String token = differentJwtService.generateAccessToken(
                investigatorId, ROLE
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    @DisplayName("잘못된 발급자의 JWT 검증 실패")
    void validateDifferentIssuer_fail() {

        JwtService differentJwtService = new JwtService(
                jwtEncoder, "unknown-service", EXPIRATION
        );

        String token = differentJwtService.generateAccessToken(
                investigatorId, ROLE
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    /**
     * 테스트 전용 비밀키를 생성한다.
     */
    private SecretKey generateSecretKey() {

        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);

        return new SecretKeySpec(key, "HmacSHA256");
    }

    /**
     * JWT를 발급하고 검증된 객체를 반환한다.
     */
    private Jwt generateAndDecode() {

        String token = jwtService.generateAccessToken(
                investigatorId, ROLE
        );

        return jwtDecoder.decode(token);
    }
}
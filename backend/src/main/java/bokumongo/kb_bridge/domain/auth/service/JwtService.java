package bokumongo.kb_bridge.domain.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * 조사자 인증 토큰 발급
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long expiration;

    // JWT 발급 객체 및 환경설정 주입
    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration}") long expiration) {

        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.expiration = expiration;
    }

    // JWT 인증 토큰 발급
    public String generateAccessToken(UUID investigatorId, String role) {

        Instant now = Instant.now();

        // JWT에 포함할 정보
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(investigatorId.toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .claim("role", role)
                .build();

        // 서명 알고리즘 설정
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        // JWT 생성 및 반환
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
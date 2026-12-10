package bokumongo.kb_bridge.domain.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * JWT 발급 서비스
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final long expiration;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration}") long expiration
    ) {
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.expiration = expiration;
    }

    /**
     * 조사자 ID와 권한을 기반으로 Access Token을 발급한다.
     */
    public String generateAccessToken(UUID investigatorId, String role) {

        // 1. 토큰 발급 시각
        Instant now = Instant.now();

        // 2. JWT Header 구성
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // 3. JWT Payload 구성
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(investigatorId.toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .claim("role", role)
                .build();

        // 4. JWT 서명 및 발급
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
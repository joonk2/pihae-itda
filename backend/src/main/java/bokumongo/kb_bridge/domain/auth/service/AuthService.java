package bokumongo.kb_bridge.domain.auth.service;

import bokumongo.kb_bridge.domain.auth.dto.LoginRequest;
import bokumongo.kb_bridge.domain.auth.dto.LoginResponse;
import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;
import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import bokumongo.kb_bridge.domain.investigator.repository.InvestigatorRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * 조사자 로그인 및 정보 조회
 */
@Service
public class AuthService {

    private final InvestigatorRepository investigatorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long expiration;

    // 의존성 주입
    public AuthService(
            InvestigatorRepository investigatorRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${jwt.expiration}") long expiration) {

        this.investigatorRepository = investigatorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.expiration = expiration;
    }

    // 조사자 로그인
    public LoginResponse login(LoginRequest request) {

        // 1. 로그인 아이디로 조사자 조회
        Investigator investigator = investigatorRepository
                .findByLoginId(request.loginId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "인증에 실패했습니다."));

        // 2. 계정 활성 여부 및 비밀번호 검증
        if (!investigator.isActive() ||
                !passwordEncoder.matches(
                        request.password(), investigator.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "인증에 실패했습니다.");
        }

        // 3. JWT 발급
        String accessToken = jwtService.generateAccessToken(
                investigator.getId(),
                investigator.getRole()
        );

        // 4. 로그인 응답 반환
        return new LoginResponse(accessToken, expiration);
    }

    // 현재 로그인한 조사자 정보 조회
    public InvestigatorResponse me(UUID investigatorId) {

        // 1. 조사자 조회
        Investigator investigator = investigatorRepository
                .findById(investigatorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "인증에 실패했습니다."));

        // 2. 계정 활성 여부 확인
        if (!investigator.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "인증에 실패했습니다.");
        }

        // 3. 필요한 정보만 DTO로 반환
        return new InvestigatorResponse(
                investigator.getId(),
                investigator.getLoginId(),
                investigator.getName(),
                investigator.getOrganization(),
                investigator.getRole()
        );
    }
}
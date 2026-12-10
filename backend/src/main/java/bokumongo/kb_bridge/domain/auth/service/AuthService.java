package bokumongo.kb_bridge.domain.auth.service;

import bokumongo.kb_bridge.domain.auth.dto.LoginRequest;
import bokumongo.kb_bridge.domain.auth.dto.LoginResponse;
import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;
import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import bokumongo.kb_bridge.domain.investigator.service.InvestigatorService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.beans.factory.annotation.Value;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * 현장조사자 Mock 인증 서비스
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final InvestigatorService investigatorService;
    private final JwtService jwtService;
    private final long expiration;
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public AuthService(InvestigatorService investigatorService,
                        JwtService jwtService,
                        @Value("${jwt.expiration}") long expiration

    ) {
        this.investigatorService = investigatorService;
        this.jwtService = jwtService;
        this.expiration = expiration;
    }

    /**
     * 사전 등록된 현장조사자의 계정 정보를 검증한다.
     */
    public LoginResponse login(LoginRequest request) {

        // 1. 소속 기관과 조사자 식별번호로 계정 조회
        Investigator investigator;
        try {
            investigator = investigatorService.findByEmployeeNo(
                request.organization(),
                request.employeeNo()
            );
        }
        catch (IllegalArgumentException e) {
            log.warn("로그인 실패: 미등록 계정");
            throw e;
        }

        // 2. 계정 활성화 여부 검증
        try {
            investigatorService.validateActive(investigator);
        }
        catch (IllegalStateException e) {
            log.warn("로그인 실패: 비활성 계정");
            throw e;
        }



        // 3. Access Token 발급
        String accessToken = jwtService.generateAccessToken(
            investigator.getId(),
            investigator.getRole()
        );

        // 4. 로그인 성공 로그 기록
        log.info("로그인 성공: investigatorId={}", investigator.getId());

        // 5.로그인 응답 반환
        return new LoginResponse(
                accessToken,
                "Bearer",
                expiration,
                InvestigatorResponse.from(investigator)
        );
    }
}
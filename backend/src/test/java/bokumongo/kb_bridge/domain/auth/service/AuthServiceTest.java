package bokumongo.kb_bridge.domain.auth.service;

import bokumongo.kb_bridge.domain.auth.dto.LoginRequest;
import bokumongo.kb_bridge.domain.auth.dto.LoginResponse;
import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import bokumongo.kb_bridge.domain.investigator.service.InvestigatorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;


/**
 * 현장조사자 Mock 인증 서비스 단위 테스트
 */
@ExtendWith({MockitoExtension.class,
OutputCaptureExtension.class
})
class AuthServiceTest {

    private static final long EXPIRATION = 3600L;
    private static final String ACCESS_TOKEN = "test-access-token";

    @Mock
    private InvestigatorService investigatorService;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    private Investigator investigator;
    private LoginRequest request;
    private UUID investigatorId;

    @BeforeEach
    void setUp() {

        // 1. 테스트용 AuthService 생성
        authService = new AuthService(
                investigatorService,
                jwtService,
                EXPIRATION
        );

        // 2. 테스트용 조사자 생성
        investigatorId = UUID.randomUUID();

        investigator = new Investigator(
                "EMP001",
                "테스트 조사자",
                "울산광역시",
                "INVESTIGATOR"
        );

        // 3. 테스트용 UUID 설정
        ReflectionTestUtils.setField(
                investigator,
                "id",
                investigatorId
        );

        // 4. 로그인 요청 생성
        request = new LoginRequest(
                "울산광역시",
                "EMP001"
        );
    }

    @Test
    @DisplayName("등록된 활성 계정 로그인 성공")
    void login_success(CapturedOutput output) {

        // 1. 조사자 조회 결과 설정
        when(investigatorService.findByEmployeeNo(
                request.organization(),
                request.employeeNo()
        )).thenReturn(investigator);

        // 2. JWT 발급 결과 설정
        when(jwtService.generateAccessToken(
                investigatorId,
                investigator.getRole()
        )).thenReturn(ACCESS_TOKEN);

        // 3. 로그인 실행
        LoginResponse response = authService.login(request);

        // 4. 로그인 응답 검증
        assertAll(
                () -> assertEquals(ACCESS_TOKEN, response.accessToken()),
                () -> assertEquals("Bearer", response.tokenType()),
                () -> assertEquals(EXPIRATION, response.expiresIn()),
                () -> assertEquals(investigatorId, response.investigator().id()),
                () -> assertEquals("EMP001", response.investigator().employeeNo()),
                () -> assertEquals("테스트 조사자", response.investigator().name()),
                () -> assertEquals("울산광역시", response.investigator().organization()),
                () -> assertEquals("INVESTIGATOR", response.investigator().role()),
                () -> assertTrue(response.investigator().active())
        );

        // 5. 계정 검증 및 JWT 발급 호출 확인
        verify(investigatorService).validateActive(investigator);

        verify(jwtService).generateAccessToken(
                investigatorId,
                investigator.getRole()
        );

        // 로그인 성공 로그 검증
        assertTrue(output.getAll().contains("로그인 성공: investigatorId=" + investigatorId));

        // Access Token 노출 방지 검증
        assertFalse(output.getAll().contains(ACCESS_TOKEN));
    }


    @Test
    @DisplayName("등록되지 않은 계정 로그인 실패")
    void login_notFound(CapturedOutput output) {

        // 1. 미등록 계정 조회 결과 설정
        when(investigatorService.findByEmployeeNo(
                request.organization(),
                request.employeeNo()
        )).thenThrow(
                new IllegalArgumentException("존재하지 않는 조사자입니다.")
        );

        // 2. 로그인 실패 검증
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        // 3. 계정 검증 및 JWT 발급 미호출 확인
        verify(investigatorService, never()).validateActive(any());
        verifyNoInteractions(jwtService);


        // 미등록 계정 로그인 실패 로그 검증
        assertTrue(output.getAll().contains("미등록 계정"));

    }

    @Test
    @DisplayName("비활성화된 계정 로그인 실패")
    void login_inactive(CapturedOutput output) {

        // 1. 조사자 계정 비활성화
        investigator.deactivate();

        when(investigatorService.findByEmployeeNo(
                request.organization(),
                request.employeeNo()
        )).thenReturn(investigator);

        // 2. 비활성 계정 검증 결과 설정
        doThrow(
                new IllegalStateException("비활성화된 조사자 계정입니다.")
        ).when(investigatorService).validateActive(investigator);

        // 3. 로그인 실패 검증
        assertThrows(
                IllegalStateException.class,
                () -> authService.login(request)
        );

        // 4. JWT 발급 미호출 확인
        verify(investigatorService).validateActive(investigator);
        verifyNoInteractions(jwtService);

        // 비활성 계정 로그인 실패 로그 검증
        assertTrue(output.getAll().contains("로그인 실패: 비활성 계정"));
    }




}
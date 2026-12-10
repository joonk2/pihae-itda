package bokumongo.kb_bridge.global.config;

import bokumongo.kb_bridge.domain.auth.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.BeforeEach;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;



/**
 * Spring Security HTTP 접근 제어 테스트
 */
@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("테스트 환경에서 로그인 API 접근 허용")
    void login_permitted() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("JWT 없이 API 접근 시 인증 실패")
    void access_withoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("잘못된 JWT로 API 접근 시 인증 실패")
    void access_invalidToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("정상 JWT라도 허용되지 않은 API 접근 차단")
    void access_denied() throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(),
                "INVESTIGATOR"
        );

        mockMvc.perform(get("/api/v1/unknown")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }



    // 정상 역할 접근 테스트 추가
    @Test
    @DisplayName("조사자 역할을 가진 JWT의 API 접근 허용")
    void access_investigator() throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(), "INVESTIGATOR"
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }


    // 다른 역할 접근 차단 테스트 추가
    @Test
    @DisplayName("조사자가 아닌 역할의 API 접근 차단")
    void access_wrongRole() throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(), "UNKNOWN"
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }




    // 역할이 없는 JWT 접근 차단 테스트 추가
    @Test
    @DisplayName("역할 권한이 없는 JWT의 API 접근 차단")
    void access_withoutRole() throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(), ""
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }




    @Test
    @DisplayName("JWT 없이 접근하면 인증 실패 로그를 기록한다")
    void log_withoutToken(CapturedOutput output) throws Exception {

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        assertTrue(output.getAll().contains("인증 실패:"));
    }

    @Test
    @DisplayName("유효하지 않은 JWT로 접근하면 인증 실패 로그를 기록한다")
    void log_invalidToken(CapturedOutput output) throws Exception {

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        assertTrue(output.getAll().contains("인증 실패:"));
    }

    @Test
    @DisplayName("접근 권한이 부족하면 접근 거부 로그를 기록한다")
    void log_accessDenied(CapturedOutput output) throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(),
                "UNKNOWN"
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        assertTrue(output.getAll().contains("접근 거부:"));
    }





}
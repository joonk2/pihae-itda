package bokumongo.kb_bridge.global.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import bokumongo.kb_bridge.domain.auth.service.JwtService;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;



/**
 * 개발 환경에서 사용하는 Mock 인증이 실제 운영 환경에서도 허용되는 보안 사고를 방지
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/pihae_itda_test"
})
@ActiveProfiles({"test", "prod"})
class ProductionSecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;


    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("운영 환경에서 Mock 로그인 접근 차단")
    void login_deniedInProduction() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login"))
                .andExpect(status().isUnauthorized());
    }




    @Test
    @DisplayName("운영 환경에서 정상 JWT의 조사자 API 접근 차단")
    void access_deniedInProduction() throws Exception {

        String token = jwtService.generateAccessToken(
                UUID.randomUUID(), "INVESTIGATOR"
        );

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }




}
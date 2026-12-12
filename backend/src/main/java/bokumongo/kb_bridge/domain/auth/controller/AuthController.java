package bokumongo.kb_bridge.domain.auth.controller;

import bokumongo.kb_bridge.domain.auth.dto.LoginRequest;
import bokumongo.kb_bridge.domain.auth.dto.LoginResponse;
import bokumongo.kb_bridge.domain.auth.service.AuthService;
import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * 조사자 인증 API
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    // 의존성 주입
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 조사자 로그인
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // 현재 로그인한 조사자 정보 조회
    @GetMapping("/me")
    public InvestigatorResponse me(@AuthenticationPrincipal Jwt jwt) {
        UUID investigatorId = UUID.fromString(jwt.getSubject());
        return authService.me(investigatorId);
    }
}
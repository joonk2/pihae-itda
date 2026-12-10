package bokumongo.kb_bridge.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * JWT 인증 실패 처리
 */
@Component
public class JwtAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    private final BearerTokenAuthenticationEntryPoint delegate =
            new BearerTokenAuthenticationEntryPoint();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) {

        // 1. 인증 실패 로그 기록
        log.warn("인증 실패: method={}, type={}",
                request.getMethod(),
                exception.getClass().getSimpleName());

        // 2. Spring Security 기본 인증 실패 응답 처리
        delegate.commence(request, response, exception);
    }
}
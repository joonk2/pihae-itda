package bokumongo.kb_bridge.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * API 접근 권한 거부 처리
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAccessDeniedHandler.class);

    private final BearerTokenAccessDeniedHandler delegate =
            new BearerTokenAccessDeniedHandler();

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) {

        // 1. 접근 거부 로그 기록
        log.warn("접근 거부: method={}, path={}",
                request.getMethod(),
                request.getRequestURI());

        // 2. Spring Security 기본 접근 거부 응답 처리
        delegate.handle(request, response, exception);
    }
}
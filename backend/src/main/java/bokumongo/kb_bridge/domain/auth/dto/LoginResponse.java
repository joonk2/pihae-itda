package bokumongo.kb_bridge.domain.auth.dto;

/**
 * 조사자 로그인 응답 DTO
 */
public record LoginResponse(

    // JWT 인증 토큰
    String accessToken,

    // 토큰 유효기간 (초)
    long expiresIn

) {
}
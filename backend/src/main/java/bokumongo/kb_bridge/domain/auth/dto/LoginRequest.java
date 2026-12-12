package bokumongo.kb_bridge.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 조사자 로그인 요청 데이터
 */
public record LoginRequest(

    // 로그인 아이디
    @NotBlank
    String loginId,

    // 비밀번호
    @NotBlank
    String password

) {
}
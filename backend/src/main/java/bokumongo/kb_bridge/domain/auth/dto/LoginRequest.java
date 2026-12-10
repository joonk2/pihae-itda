package bokumongo.kb_bridge.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 현장조사자 Mock 로그인 요청 DTO
 */
public record LoginRequest(

        @NotBlank(message = "소속 기관을 입력해주세요.")
        @Size(max = 100)
        String organization,

        @NotBlank(message = "조사자 식별번호를 입력해주세요.")
        @Size(max = 50)
        String employeeNo

) {
}
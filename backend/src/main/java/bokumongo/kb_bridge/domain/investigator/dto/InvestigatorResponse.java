package bokumongo.kb_bridge.domain.investigator.dto;

import java.util.UUID;

/**
 * 현장조사자 정보 응답 DTO
 */
public record InvestigatorResponse(

    UUID id,             // 조사자 고유 식별자
    String loginId,      // 로그인 아이디
    String name,         // 조사자 이름
    String organization, // 소속 기관
    String role          // 사용자 권한

) {
}
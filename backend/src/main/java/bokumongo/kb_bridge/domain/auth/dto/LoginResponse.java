package bokumongo.kb_bridge.domain.auth.dto;

import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;

/**
 * 현장조사자 로그인 응답 DTO
 */
public record LoginResponse(

        /*
        발급된 JWT, Bearer, 토큰유효기간(초), 로그인한 조사자 정보
        */
        String accessToken,
        String tokenType,
        long expiresIn,
        InvestigatorResponse investigator

) {
}
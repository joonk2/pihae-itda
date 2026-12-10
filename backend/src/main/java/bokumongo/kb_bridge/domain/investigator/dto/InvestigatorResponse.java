package bokumongo.kb_bridge.domain.investigator.dto;

import bokumongo.kb_bridge.domain.investigator.entity.Investigator;

import java.util.UUID;

/**
 * 현장조사자 응답 DTO
 *
 * Entity를 외부에 직접 노출하지 않고,
 * 응답에 필요한 조사자 정보만 전달한다.
 */
public record InvestigatorResponse(
        UUID id,
        String employeeNo,
        String name,
        String organization,
        String role,
        boolean active
) {

    /**
     * Investigator Entity를 응답 DTO로 변환한다.
     *
     * @param investigator 현장조사자 Entity
     * @return 현장조사자 응답 DTO
     */
    public static InvestigatorResponse from(Investigator investigator) {
        return new InvestigatorResponse(
                investigator.getId(),
                investigator.getEmployeeNo(),
                investigator.getName(),
                investigator.getOrganization(),
                investigator.getRole(),
                investigator.isActive()
        );
    }
}
package bokumongo.kb_bridge.domain.investigator.service;

import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;
import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import bokumongo.kb_bridge.domain.investigator.repository.InvestigatorRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 현장조사자 Service
 *
 * 현장조사자 조회 및 계정 상태 검증을 담당한다.
 */
@Service
@Transactional(readOnly = true)
public class InvestigatorService {

    private final InvestigatorRepository investigatorRepository;

    /**
     * 생성자 주입을 통해 Repository 의존성을 전달받는다.
     */
    public InvestigatorService(
            InvestigatorRepository investigatorRepository
    ) {
        this.investigatorRepository = investigatorRepository;
    }

    /**
     * 현장조사자 정보를 조회하고 응답 DTO로 변환한다.
     *
     * @param id 조사자 고유 식별자
     * @return 현장조사자 응답 DTO
     */
    public InvestigatorResponse getInvestigator(UUID id) {
        return InvestigatorResponse.from(findById(id));
    }

    /**
     * UUID를 기준으로 현장조사자를 조회한다.
     *
     * @param id 조사자 고유 식별자
     * @return 현장조사자 Entity
     */
    public Investigator findById(UUID id) {
        return investigatorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 조사자입니다."
                        )
                );
    }

    /**
     * 소속 기관과 식별번호를 기준으로 현장조사자를 조회한다.
     *
     * @param organization 소속 기관
     * @param employeeNo 기관 내 조사자 식별번호
     * @return 현장조사자 Entity
     */
    public Investigator findByEmployeeNo(
            String organization,
            String employeeNo
    ) {
        return investigatorRepository
                .findByOrganizationAndEmployeeNo(
                        organization,
                        employeeNo
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "존재하지 않는 조사자입니다."
                        )
                );
    }

    /**
     * 현장조사자의 계정 활성화 여부를 검증한다.
     *
     * @param investigator 검증할 현장조사자
     */
    public void validateActive(Investigator investigator) {

        // 비활성화된 계정은 서비스 이용 제한
        if (!investigator.isActive()) {
            throw new IllegalStateException(
                    "비활성화된 조사자 계정입니다."
            );
        }
    }
}
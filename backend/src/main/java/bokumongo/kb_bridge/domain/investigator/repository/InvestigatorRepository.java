package bokumongo.kb_bridge.domain.investigator.repository;

import bokumongo.kb_bridge.domain.investigator.entity.Investigator;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * 현장조사자 Repository
 *
 * 현장조사자 정보의 저장, 조회 및 중복 여부 확인을 담당한다.
 * Spring Data JPA의 기본 CRUD 기능을 재사용한다.
 */
public interface InvestigatorRepository
        extends JpaRepository<Investigator, UUID> {

    /**
     * 소속 기관과 조사자 식별번호를 기준으로 조회한다.
     *
     * @param organization 소속 기관
     * @param employeeNo 기관 내 조사자 식별번호
     * @return 현장조사자 정보
     */
    Optional<Investigator> findByOrganizationAndEmployeeNo(
            String organization,
            String employeeNo
    );

    /**
     * 동일 기관 내 조사자 식별번호의 중복 여부를 확인한다.
     *
     * @param organization 소속 기관
     * @param employeeNo 기관 내 조사자 식별번호
     * @return 조사자 존재 여부
     */
    boolean existsByOrganizationAndEmployeeNo(
            String organization,
            String employeeNo
    );
}
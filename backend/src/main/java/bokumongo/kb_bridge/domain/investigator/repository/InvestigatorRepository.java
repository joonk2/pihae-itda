package bokumongo.kb_bridge.domain.investigator.repository;

import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * 현장조사자 데이터 조회
 */
public interface InvestigatorRepository
        extends JpaRepository<Investigator, UUID> {

    // 로그인 아이디로 조사자 조회
    Optional<Investigator> findByLoginId(String loginId);
}
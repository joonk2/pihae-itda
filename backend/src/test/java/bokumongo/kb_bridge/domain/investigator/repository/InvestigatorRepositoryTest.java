package bokumongo.kb_bridge.domain.investigator.repository;

import bokumongo.kb_bridge.domain.investigator.entity.Investigator;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


import java.time.Instant;


/**
 * 현장조사자 Repository 연동 테스트
 *
 * 실제 PostgreSQL을 사용하여 저장, 조회, 수정 및
 * 데이터베이스 제약조건을 검증한다.
 *
 * 각 테스트 종료 후 트랜잭션을 롤백한다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class InvestigatorRepositoryTest {

    @Autowired
    private InvestigatorRepository investigatorRepository;

    @Autowired
    private EntityManager entityManager;

    private Investigator investigator;

    /**
     * 각 테스트 실행 전 DB 확인 및 테스트 데이터 초기화
     */
    @BeforeEach
    void setUp() {

        // 테스트 전용 DB 연결 여부 확인
        String databaseName = (String) entityManager
                .createNativeQuery("SELECT current_database()")
                .getSingleResult();

        assertEquals("pihae_itda_test", databaseName);

        investigator = new Investigator(
                "EMP001",
                "테스트 조사자",
                "울산광역시",
                "INVESTIGATOR"
        );
    }

    @Test
    @DisplayName("현장조사자 저장 및 UUID 자동 생성")
    void save_success() {

        // When
        Investigator saved =
                investigatorRepository.saveAndFlush(investigator);

        // Then
        assertNotNull(saved.getId());
        assertTrue(saved.isActive());
    }

    @Test
    @DisplayName("UUID를 기준으로 현장조사자 조회")
    void findById_success() {

        // Given
        UUID id = investigatorRepository
                .saveAndFlush(investigator)
                .getId();

        entityManager.clear();

        // When
        Investigator found = investigatorRepository.findById(id)
                .orElseThrow();

        // Then
        assertAll(
                () -> assertEquals(id, found.getId()),
                () -> assertEquals("EMP001", found.getEmployeeNo()),
                () -> assertEquals("테스트 조사자", found.getName()),
                () -> assertEquals("울산광역시", found.getOrganization()),
                () -> assertEquals("INVESTIGATOR", found.getRole()),
                () -> assertTrue(found.isActive())
        );
    }

    @Test
    @DisplayName("소속 기관과 조사자 식별번호를 기준으로 조회")
    void findByOrganizationAndEmployeeNo_success() {

        // Given
        investigatorRepository.saveAndFlush(investigator);
        entityManager.clear();

        // When
        Investigator found = investigatorRepository
                .findByOrganizationAndEmployeeNo(
                        "울산광역시", "EMP001"
                )
                .orElseThrow();

        // Then
        assertEquals(investigator.getId(), found.getId());
    }

    @Test
    @DisplayName("현장조사자 존재 여부 확인")
    void existsByOrganizationAndEmployeeNo_success() {

        // Given
        investigatorRepository.saveAndFlush(investigator);
        entityManager.clear();

        // When & Then
        assertTrue(
                investigatorRepository
                        .existsByOrganizationAndEmployeeNo(
                                "울산광역시", "EMP001"
                        )
        );

        assertFalse(
                investigatorRepository
                        .existsByOrganizationAndEmployeeNo(
                                "울산광역시", "UNKNOWN"
                        )
        );
    }

    @Test
    @DisplayName("생성 및 수정 시각 자동 기록")
    void auditing_success() {

        // Given
        UUID id = investigatorRepository
                .saveAndFlush(investigator)
                .getId();

        entityManager.clear();

        // When
        Investigator found = investigatorRepository.findById(id)
                .orElseThrow();

        // Then
        assertNotNull(found.getCreatedAt());
        assertNotNull(found.getUpdatedAt());
    }

    @Test
    @DisplayName("현장조사자 계정 비활성화")
    void deactivate_success() {

        // Given
        Investigator saved =
                investigatorRepository.saveAndFlush(investigator);

        UUID id = saved.getId();

        // When
        saved.deactivate();

        entityManager.flush();
        entityManager.clear();

        // Then
        Investigator found = investigatorRepository.findById(id)
                .orElseThrow();

        assertFalse(found.isActive());
    }

    @Test
    @DisplayName("동일 기관 내 조사자 식별번호 중복 등록 방지")
    void save_duplicateEmployeeNo() {

        // Given
        investigatorRepository.saveAndFlush(investigator);

        Investigator duplicate = new Investigator(
                "EMP001",
                "중복 조사자",
                "울산광역시",
                "INVESTIGATOR"
        );

        // When & Then
        assertThrows(
                DataIntegrityViolationException.class,
                () -> investigatorRepository.saveAndFlush(duplicate)
        );
    }

    @Test
    @DisplayName("서로 다른 기관에서는 동일한 조사자 식별번호 사용 가능")
    void save_sameEmployeeNoDifferentOrganization() {

        // Given
        investigatorRepository.saveAndFlush(investigator);

        Investigator another = new Investigator(
                "EMP001",
                "다른 기관 조사자",
                "부산광역시",
                "INVESTIGATOR"
        );

        // When & Then
        assertDoesNotThrow(
                () -> investigatorRepository.saveAndFlush(another)
        );
    }





    @Test
    @DisplayName("조사자 정보 수정 시 수정 시각 자동 갱신")
    void auditing_update_success() throws InterruptedException {

        // Given: 조사자 저장
        UUID id = investigatorRepository
                .saveAndFlush(investigator)
                .getId();

        entityManager.clear();

        Investigator saved = investigatorRepository.findById(id)
                .orElseThrow();

        Instant createdAt = saved.getCreatedAt();
        Instant updatedAt = saved.getUpdatedAt();

        // 생성 시각과 수정 시각의 차이 확보
        Thread.sleep(100);

        // When: 계정 비활성화
        saved.deactivate();

        entityManager.flush();
        entityManager.clear();

        // Then: 실제 DB에서 수정 결과 조회
        Investigator found = investigatorRepository.findById(id)
                .orElseThrow();

        assertAll(
                // 생성 시각은 변경되지 않아야 한다.
                () -> assertEquals(createdAt, found.getCreatedAt()),

                // 수정 시각은 이전보다 늦어야 한다.
                () -> assertTrue(found.getUpdatedAt().isAfter(updatedAt)),

                // 계정 상태가 변경되어야 한다.
                () -> assertFalse(found.isActive())
        );
    }

    

}
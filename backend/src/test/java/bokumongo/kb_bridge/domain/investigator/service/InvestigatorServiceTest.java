package bokumongo.kb_bridge.domain.investigator.service;

import bokumongo.kb_bridge.domain.investigator.dto.InvestigatorResponse;
import bokumongo.kb_bridge.domain.investigator.entity.Investigator;
import bokumongo.kb_bridge.domain.investigator.repository.InvestigatorRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 현장조사자 Service 단위 테스트
 *
 * Mockito를 사용하여 Repository를 가상 객체로 대체하고,
 * 실제 DB 연결 없이 Service의 비즈니스 로직을 검증한다.
 */
@ExtendWith(MockitoExtension.class)
class InvestigatorServiceTest {

    // 가상 Repository 객체 생성
    @Mock
    private InvestigatorRepository investigatorRepository;

    // 가상 Repository를 Service에 주입
    @InjectMocks
    private InvestigatorService investigatorService;

    private UUID investigatorId;
    private Investigator investigator;

    /**
     * 각 테스트 실행 전 공통 테스트 데이터 초기화
     */
    @BeforeEach
    void setUp() {
        investigatorId = UUID.randomUUID();

        investigator = new Investigator(
                "EMP001",
                "테스트 조사자",
                "울산광역시",
                "INVESTIGATOR"
        );
    }

    @Test
    @DisplayName("UUID를 기준으로 조사자 조회 성공")
    void findById_success() {

        // Given: Repository 조회 결과 설정
        when(investigatorRepository.findById(investigatorId))
                .thenReturn(Optional.of(investigator));

        // When: 조사자 조회
        Investigator result =
                investigatorService.findById(investigatorId);

        // Then: 조회 결과 및 Repository 호출 검증
        assertSame(investigator, result);

        verify(investigatorRepository).findById(investigatorId);
    }

    @Test
    @DisplayName("존재하지 않는 UUID 조회 시 예외 발생")
    void findById_notFound() {

        // Given: 조회 결과 없음
        when(investigatorRepository.findById(investigatorId))
                .thenReturn(Optional.empty());

        // When & Then: 예외 발생 검증
        assertThrows(
                IllegalArgumentException.class,
                () -> investigatorService.findById(investigatorId)
        );
    }

    @Test
    @DisplayName("소속 기관과 식별번호를 기준으로 조사자 조회 성공")
    void findByEmployeeNo_success() {

        // Given
        when(investigatorRepository
                .findByOrganizationAndEmployeeNo(
                        "울산광역시", "EMP001"
                ))
                .thenReturn(Optional.of(investigator));

        // When
        Investigator result =
                investigatorService.findByEmployeeNo(
                        "울산광역시", "EMP001"
                );

        // Then
        assertSame(investigator, result);
    }

    @Test
    @DisplayName("존재하지 않는 조사자 식별번호 조회 시 예외 발생")
    void findByEmployeeNo_notFound() {

        // Given
        when(investigatorRepository
                .findByOrganizationAndEmployeeNo(
                        "울산광역시", "UNKNOWN"
                ))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> investigatorService.findByEmployeeNo(
                        "울산광역시", "UNKNOWN"
                )
        );
    }

    @Test
    @DisplayName("활성화된 조사자 계정 검증 성공")
    void validateActive_success() {

        // 활성화된 계정은 예외가 발생하지 않아야 한다.
        assertDoesNotThrow(
                () -> investigatorService.validateActive(investigator)
        );
    }

    @Test
    @DisplayName("비활성화된 조사자 계정 검증 시 예외 발생")
    void validateActive_inactive() {

        // Given: 계정 비활성화
        investigator.deactivate();

        // When & Then
        assertThrows(
                IllegalStateException.class,
                () -> investigatorService.validateActive(investigator)
        );
    }

    @Test
    @DisplayName("조사자 Entity의 응답 DTO 변환 성공")
    void getInvestigator_success() {

        // Given
        when(investigatorRepository.findById(investigatorId))
                .thenReturn(Optional.of(investigator));

        // When
        InvestigatorResponse response =
                investigatorService.getInvestigator(investigatorId);

        // Then: DTO 필드 검증
        assertAll(
                () -> assertEquals("EMP001", response.employeeNo()),
                () -> assertEquals("테스트 조사자", response.name()),
                () -> assertEquals("울산광역시", response.organization()),
                () -> assertEquals("INVESTIGATOR", response.role()),
                () -> assertTrue(response.active())
        );
    }
}
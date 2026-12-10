package bokumongo.kb_bridge.domain.investigator.entity;

import bokumongo.kb_bridge.global.entity.BaseTimeEntity;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * 현장조사자 Entity
 *
 * 현장조사자의 기본 정보와 계정 상태를 관리한다.
 * 생성 및 수정 시각은 BaseTimeEntity에서 관리한다.
 */
@Entity
@Table(
        name = "investigators",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_investigator_organization_employee_no",
                        columnNames = {"organization", "employee_no"}
                )
        }
)
public class Investigator extends BaseTimeEntity {

    // 현장조사자 고유 식별자 (UUID 자동 생성)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 기관 내 조사자 식별번호
    @Column(name = "employee_no", nullable = false, length = 50)
    private String employeeNo;

    // 조사자 이름
    @Column(nullable = false, length = 100)
    private String name;

    // 소속 기관
    @Column(nullable = false, length = 100)
    private String organization;

    // 사용자 권한
    @Column(nullable = false, length = 20)
    private String role;

    // 계정 활성화 여부
    @Column(nullable = false)
    private boolean active = true;

    /**
     * JPA에서 사용하는 기본 생성자
     */
    protected Investigator() {
    }

    /**
     * 현장조사자 생성
     *
     * @param employeeNo 기관 내 조사자 식별번호
     * @param name 조사자 이름
     * @param organization 소속 기관
     * @param role 사용자 권한
     */
    public Investigator(
            String employeeNo,
            String name,
            String organization,
            String role
    ) {
        this.employeeNo = employeeNo;
        this.name = name;
        this.organization = organization;
        this.role = role;
    }

    /**
     * 조사자 계정 활성화
     */
    public void activate() {
        this.active = true;
    }

    /**
     * 조사자 계정 비활성화
     */
    public void deactivate() {
        this.active = false;
    }

    public UUID getId() {
        return id;
    }

    public String getEmployeeNo() {
        return employeeNo;
    }

    public String getName() {
        return name;
    }

    public String getOrganization() {
        return organization;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }
}
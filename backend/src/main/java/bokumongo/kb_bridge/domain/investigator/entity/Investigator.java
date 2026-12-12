package bokumongo.kb_bridge.domain.investigator.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * 사전 등록된 현장조사자의 계정 및 소속 정보 관리
 */
@Entity
@Table(name = "investigators")
public class Investigator {

    // 조사자 고유 식별자
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // 로그인 아이디
    @Column(nullable = false, unique = true, length = 50)
    private String loginId;

    // BCrypt 해시 비밀번호
    @Column(nullable = false, length = 255)
    private String password;

    // 조사자 이름
    @Column(nullable = false, length = 100)
    private String name;

    // 소속 기관
    @Column(nullable = false, length = 100)
    private String organization;

    // 사용자 권한
    @Column(nullable = false, length = 20)
    private String role;

    // 계정 활성 여부
    @Column(nullable = false)
    private boolean active;

    // 생성 일시
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    // 수정 일시
    @Column(nullable = false)
    private Instant updatedAt;





    // ------------- JPA 기본 생성자 --------------
    protected Investigator() {
    }

    public UUID getId() {
        return id;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getPassword() {
        return password;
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
package bokumongo.kb_bridge.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing 활성화 설정
 *
 * Entity의 생성 시각과 수정 시각을 자동으로 관리한다.
 * BaseTimeEntity의 @CreatedDate, @LastModifiedDate가
 * 정상적으로 동작하도록 설정한다.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
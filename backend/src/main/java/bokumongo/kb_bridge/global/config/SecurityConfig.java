package bokumongo.kb_bridge.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * API 인증 및 접근 권한 설정
 */
@Configuration
public class SecurityConfig {

    // 비밀번호 해시 및 검증 객체
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // API 보안 설정
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // 사용하지 않는 기본 인증 기능 비활성화
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                // 서버 세션을 사용하지 않음
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))


                // API 접근 권한 설정
                .authorizeHttpRequests(auth -> auth
                        // Swagger UI 및 API 문서 접근 허용
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html",
                                        "/v3/api-docs/**").permitAll()

                        // 로그인: 인증 없이 접근 허용
                        .requestMatchers("/api/v1/auth/login").permitAll()

                        // 내 정보 조회: JWT 인증 필요
                        .requestMatchers("/api/v1/auth/me").authenticated()

                        // 그 외 모든 요청 차단
                        .anyRequest().denyAll())


                // JWT 인증 적용
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults()));

        return http.build();
    }
}
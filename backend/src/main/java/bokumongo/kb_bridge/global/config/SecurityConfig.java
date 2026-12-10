package bokumongo.kb_bridge.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;



import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;


import bokumongo.kb_bridge.global.security.JwtAuthenticationEntryPoint;
import bokumongo.kb_bridge.global.security.JwtAccessDeniedHandler;


/**
 * Spring Security 인증 및 접근 제어 설정
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Environment environment,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
            JwtAccessDeniedHandler jwtAccessDeniedHandler
    ) throws Exception {

        // 1. 개발 및 시연 환경 확인
        boolean mockEnabled = environment.acceptsProfiles(
                Profiles.of("(dev | demo | test) & !prod")
        );

        http
                // 2. CSRF 비활성화
                .csrf(AbstractHttpConfigurer::disable)

                // 3. 기본 인증 방식 비활성화
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)

                // 4. 세션을 사용하지 않는 인증 방식 설정
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // 5. API 접근 권한 설정
                .authorizeHttpRequests(auth -> {

                    // 개발 및 시연 환경에서만 Mock 로그인 허용
                    if (mockEnabled) {
                        auth.requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login"
                        ).permitAll();

                        // 현장조사자 본인 정보 조회 API
                        auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/auth/me"
                        ).hasRole("INVESTIGATOR");
                    }

                    // 등록되지 않은 API 접근 차단
                    auth.anyRequest().denyAll();
                })


                // 6. 인증 및 접근권한 실패 처리
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                )


                // 7. JWT 기반 인증 설정
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(jwtAccessDeniedHandler)
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                );

        return http.build();
    }



    /**
     * JWT의 role 정보를 Spring Security 권한으로 변환한다.
    */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        // 1. JWT 권한 추출 설정
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        // 2. JWT 인증 정보 변환 설정
        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }


}
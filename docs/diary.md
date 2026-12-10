# 피해잇다 개발 일지

> 기술 검증부터 구현, 테스트, 문제 해결까지 실제 개발 과정을 기록한다.


## 2026.11.24 | 외부 API 기술 검증(PoC)

기존 아키텍처에서 선정한 외부 API의 실제 활용 가능성을 검증하였다.

| API | 검증 내용 | 결과 |
| --- | --- | --- |
| TMAP | 인증, 경로 조회 및 최적화 | 핵심 기능 검증 |
| 팜맵 | WMS 지도 데이터 조회 | 성공 |
| 기상청 ASOS | API 호출 및 기상 데이터 조회 | 성공 |

- 외부 API 응답 구조 및 활용 제약사항 확인
- 팜맵 응답 매핑과 ASOS 데이터 파싱은 상세 구현 단계에서 추가 검증 예정

---

## 2026.11.25 | 상세 명세 작성

- 기능명세서 작성 및 도메인 분리
- ERD와 테이블별 컬럼·제약조건 설계
- REST API 명세 작성 진행
- 프로젝트 디렉터리 및 패키지 구조 구성
- 도메인별 개발 순서 정리

**설계 기준:** UUID 기반 식별자, 공통 기능 분리, API 버전 관리, 가독성·유지보수성·재사용성·확장성 고려

---

## 2026.11.26 | 개발 환경 구축 및 백엔드 구현

**개발 환경**
- Spring Boot, Gradle 개발 환경 구성
- Docker 기반 PostgreSQL 구축 및 환경변수 기반 DB 연결
- 개발 DB(`pihae_itda`)와 테스트 DB(`pihae_itda_test`) 분리
- Flyway 마이그레이션 및 Hibernate 스키마 검증 설정

**구현 내용**

| 구분 | 구현 내용 |
| --- | --- |
| 공통 | BaseTimeEntity, JpaAuditingConfig |
| DB | V1__create_investigators.sql |
| Entity | Investigator |
| Repository | InvestigatorRepository |
| DTO | InvestigatorResponse |
| Service | InvestigatorService |
| 테스트 | InvestigatorServiceTest, application-test.yaml |

**문제 해결**

| 문제 | 해결 방법 |
| --- | --- |
| 빈 SQL 파일의 Flyway 이력 등록 | 로컬 개발 DB의 잘못된 이력 정리 및 V1 재작성 |
| Java 패키지 선언 누락 | 실제 디렉터리와 패키지 선언 일치 |
| 테스트 데이터 간섭 위험 | 테스트 전용 DB 및 프로파일 분리 |

**결과:** Flyway·Hibernate 검증 성공, Service 단위 테스트 7개 통과

---

## 2026.12.04 | 현장조사자(Investigator) 개발 완료

**작업 내용**
- PostgreSQL 기반 Repository 연동 테스트 작성
- UUID 생성, 저장·조회, 기관별 식별번호 중복 방지 검증
- 계정 비활성화 및 생성·수정 시각 자동 갱신 검증
- 전체 테스트 실행 및 테스트 데이터 롤백 확인

**테스트 결과**

| 테스트 | 성공 | 실패 |
| --- | ---: | ---: |
| Repository 연동 테스트 | 9 | 0 |
| Service 단위 테스트 | 7 | 0 |
| Spring Boot 기본 테스트 | 1 | 0 |
| **합계** | **17** | **0** |

- 성공률 100%, 건너뛴 테스트 0개
- 전체 빌드 24초, 테스트 보고서 기준 9.754초
- 테스트 종료 후 `investigators` 테이블 데이터 0건 확인

**문제 해결 — Gradle 빌드 실패**
- 문제: `compileJava` 실행 중 기존 빌드 디렉터리 삭제 실패
- 해결: Gradle Daemon 종료 → `build` 삭제 → 테스트 재실행
- 결과: `BUILD SUCCESSFUL` 확인 (정확한 파일 점유 프로세스는 미확인)

---



## 2026.12.10 | JWT 인증 구현

## 2026.12.10 | JWT 인증 및 접근 제어 구현

### 작업 내용

**1. JWT 인증**

- HS256 기반 JWT 발급 및 검증
- 환경변수를 통한 비밀키 및 토큰 유효기간(60분) 관리
- 등록된 활성 계정에만 JWT 발급

**2. 접근 권한 관리**

- Spring Security 기반 무상태(Stateless) 인증 구현
- 조사자 역할에 따른 API 접근 권한 제어(RBAC)
- 개발·시연·테스트 환경에서만 Mock 인증 허용
- 운영 환경에서 Mock 인증 차단

**3. 보안 로그**

- 로그인 성공 및 실패 기록
- 유효하지 않은 JWT를 통한 접근 기록
- 권한이 없는 사용자의 API 접근 거부 기록
- Access Token 등 민감정보가 로그에 노출되지 않도록 검증

**4. 테스트**

- JWT 발급 및 검증 테스트
- 계정 상태에 따른 로그인 테스트
- API 접근 권한 및 보안 로그 테스트
- 기존 기능에 영향을 주는지 확인하기 위한 회귀 테스트

### 문제 해결 및 트러블슈팅

**1. JWT 만료 시간 오류**

- 문제: 만료된 JWT를 검증하는 테스트 실패
- 원인: 만료 시간이 발급 시간보다 이전으로 설정됨
- 해결: 발급 시간과 만료 시간을 모두 과거로 설정

**2. 컴파일 오류**

- LoginResponse의 필드 변경에 맞춰 생성자 호출 수정
- AuthService의 의존성 주입 및 변수 초기화 수정
- 로그 검증에 필요한 CapturedOutput 매개변수 추가

**3. PostgreSQL 연결 오류**

- 문제: Repository 테스트 중 DB 연결 실패
- 해결: Docker 컨테이너 실행 및 PostgreSQL 연결 가능 상태 확인
- 정확한 연결 실패 원인은 미확인

**4. Spring 설정 오류**

- 문제: JWT 설정을 추가한 이후 Repository 테스트까지 실패
- 원인: application.yaml의 JWT 설정 들여쓰기 오류
- 해결: JWT 설정을 최상위 항목으로 분리
- Spring ApplicationContext 초기화 과정에서 하나의 Bean 설정 오류가 다른 기능의 테스트에도 영향을 줄 수 있음을 확인

**5. 접근 권한 테스트 오류**

- 문제: JWT 권한 변환 및 API 접근 테스트 실패
- 원인: Spring Security가 기본적으로 FACTOR_BEARER 권한을 추가하며, 일부 API 경로 설정이 잘못됨
- 해결: 역할 권한(ROLE_)을 기준으로 검증하도록 수정하고 API 경로 일치

**6. 예외 처리 개선**

기존에는 모든 예외를 Exception으로 처리했으나, 발생 원인에 따라 구분하도록 변경

| 상황 | 기존 | 변경 |
| --- | --- | --- |
| 미등록 계정 | Exception | IllegalArgumentException |
| 비활성 계정 | Exception | IllegalStateException |

- 예상하지 못한 시스템 오류가 로그인 실패로 잘못 기록되는 문제 방지
- throw e를 사용하여 기존 예외 전파 유지

**7. 로그 검증 오류**

- 문제: 로그인 기능은 정상적으로 동작하지만 로그 검증 테스트 실패
- 원인: 실제 로그와 테스트의 문자열 불일치 및 잘못된 catch 예외 타입
- 해결: 로그 메시지 통일 및 예외 타입 수정
- 문자열 연결 대신 SLF4J의 파라미터 방식({}) 사용
- Gradle 테스트 결과 XML을 통해 실제 출력 로그 확인
- 간헐적인 로그 수집 테스트 실패는 재실행 시 통과했으나 정확한 원인은 미확인

---

---
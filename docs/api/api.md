# 피해잇다 API 명세서

> v0.2 · 2026-12-13 · 복구몬GO  
> 기준: function.md v0.5.1, 기존 ERD v0.3 (22개 테이블). 인증은 현재 구현 기준이며 나머지는 설계 초안이다.

## 1. 공통 규칙

| 항목 | 규칙 (제안) |
|---|---|
| 기본 경로 | `/api/v1` |
| 통신 | REST / JSON (로컬 HTTP, 배포 HTTPS) |
| 인증 | `Authorization: Bearer {accessToken}` (JWT) |
| 식별자 | UUID 문자열 |
| JSON 필드 | camelCase (DB snake_case와 매핑) |
| 시간 | ISO 8601, 시간대 포함; 일정은 Asia/Seoul |
| 위치 | longitude, latitude (EPSG:4326); GeoJSON은 경도, 위도 순서 |
| 단위 | 면적 m², 거리 m, 이동시간 초, 조사·휴식시간 분, 피해율 % |
| 목록 | page(0부터), size(기본 20, 최대 100) |
| 파일 | multipart/form-data 업로드, PDF는 application/pdf |

아래 모든 경로는 `/api/v1`을 앞에 붙인다. `targetId`는 inspection_targets.id이다. 로그인 외 업무 API는 인증 및 기관·업무별 권한 검증을 적용할 예정이다. 현재는 로그인·내 정보 조회 및 Swagger 경로만 허용한다. 조사자 식별자는 인증 정보에서 취득하며 임의의 기관이나 담당자를 신뢰하지 않는다.

## 2. 전체 API 목록 및 요청·응답

표의 요청은 body 또는 GET query이며 경로 변수는 URL에 표시한다. 응답은 JSON DTO의 주요 필드이다. `?`는 선택 항목이다. 생성은 201, 조회·수정·계산은 200을 기본으로 한다. 로그아웃은 앱에서 처리한다. 아래 필드는 설계 계약이며 외부 API 원문 필드명이 아니다.

### 2.1 현장조사자 인증 (auth)

**상태:** 로그인 구현 및 Swagger 정상 호출 확인 / 내 정보 조회 구현 완료, 테스트 예정.

| Method | URL | 기능 | 인증 |
|---|---|---|---|
| POST | `/auth/login` | 배정 계정 로그인 | 불필요 |
| GET | `/auth/me` | 내 정보 조회 | JWT 필요 |

#### 로그인 — POST /api/v1/auth/login

요청 (JSON, 두 필드 모두 필수):

```json
{
  "loginId": "example01",
  "password": "example-password"
}
```

성공 응답 (200 OK):

```json
{
  "accessToken": "<JWT>",
  "expiresIn": 3600
}
```

#### 내 정보 조회 — GET /api/v1/auth/me

요청 헤더: `Authorization: Bearer {accessToken}`. 요청 본문 없음.

성공 응답 예시 (200 OK, 합성 데이터):

```json
{
  "id": "11111111-1111-4111-8111-111111111111",
  "loginId": "example01",
  "name": "예시 조사자",
  "organization": "예시 지자체",
  "role": "INVESTIGATOR"
}
```

#### 인증 정책

- 사전 배정된 활성 계정만 로그인 가능. 회원가입 API 없음.
- BCrypt 비밀번호 해시 검증, JWT HS256 및 Stateless 인증 사용.
- Access Token 유효기간: 환경변수 설정, 현재 3,600초.
- Flutter Secure Storage에 토큰 저장 예정. 로그아웃은 앱에서 토큰 및 인증 상태 삭제 (서버 API 없음).
- 기존 토큰은 만료 전까지 유효할 수 있음. Redis, Blacklist, Refresh Token 제외.
- 미등록·비활성 계정 및 비밀번호 불일치는 동일한 인증 실패로 처리하도록 구현. 실패 응답 테스트는 예정.
- 현재 활성 상태 확인은 로그인·내 정보 조회에 적용. 지자체별 업무 권한 및 다른 보호 API의 활성 상태 검증은 후속 구현.

연계: `investigators`.

---

### 2.2 조사 대상 및 진행 관리 (inspection)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/disaster-events` | 재해 사건 목록 | page?, size? | items, totalElements |
| POST | `/inspections` | 조사 대상 등록 | disasterEventId, farmerId?, farmlandId?, reportedAddress, reportedPnu?, cropType, damageType, location? | targetId, status, version |
| GET | `/inspections` | 목록·지도 조회 | disasterEventId?, status?, page?, size? | items, totalElements |
| GET | `/inspections/{targetId}` | 조사 상세 조회 | — | 조사 대상, 농가, 농경지, checklistTemplateId, status, version |
| PATCH | `/inspections/{targetId}` | 조사 상태·위치 수정 | version, status?, accessLocation?, location?, farmlandId? | targetId, status, version |
| GET | `/inspections/summary` | 진행 현황 | disasterEventId? | total, pending, inProgress, completed |

연계: disaster_events, inspection_targets, farmers, farmlands. 사건·농가 초기 등록은 MVP 시드 데이터로 가정한다(등록·배정 권한 미확정). 당일 대상 선택은 route에서 처리. COMPLETED는 최종 확정 API에서만 변경한다.

---

### 2.3 조사 경로 최적화 (route)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| POST | `/routes/optimize` | 일별 일정·방문 순서 계산 | routeDate, targetIds, startLocation, endLocation, startTime, returnDeadline, breakMinutes, plannedMinutes | days, deferredTargetIds, warnings |
| PUT | `/routes/{routeDate}` | 당일 일정 저장·순서 수정 | startLocation, endLocation, startTime, returnDeadline, breakMinutes, points | routeId, points |
| GET | `/routes/{routeDate}` | 당일 일정 조회 | — | routeId, points, 일정 조건 |
| POST | `/routes/{routeDate}/recalculate` | 남은 경로·지정 순서 재계산 | currentLocation, currentTime, optimizeOrder, remainingBreakMinutes | points, distanceM, travelSeconds, estimatedReturnAt, deferredTargetIds, warnings |
| PATCH | `/routes/{routeDate}/points/{pointId}` | 방문 상태 수정 | visitStatus | pointId, visitStatus, visitedAt |

연계: inspection_routes, route_points, inspection_targets.

points 저장 필드: inspectionTargetId, visitOrder, plannedMinutes. 서버는 중복 대상과 방문 순서를 검사하고 방문 완료 이력을 보존한다. 일정 저장 시 복귀 조건을 재검증하며 외부 장애 시 기존 일정은 유지한다. 길안내는 다음 대상의 accessLocation으로 TMAP 연결(앱 SDK 검증 필요). 최적화 결과의 경로 좌표·거리·시간은 정책 확인 전 영속 저장하지 않는다. 이월 대상은 다음 날짜 일정으로 확정 저장할 때 반영한다.

---

### 2.4 AI 조사 기준 도우미 (guideline)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/guidelines` | 검증 지침 목록 | cropType?, damageType?, applicableDate? | items (문서·버전·출처) |
| POST | `/guidelines/query` | RAG 기준 안내 | targetId, question | answer, references, needsReview |
| GET | `/guidelines/versions/{versionId}` | 근거 원문 정보 | — | title, revision, effectiveDate, sourceUrl, verified |

연계: guidelines, guideline_versions, guideline_chunks.

지침 등록·검증·청크 적재는 초기 관리자용 배치로 처리하는 제안이며 일반 앱에 공개하지 않는다. 근거 부족 시 needsReview=true 및 담당자 확인 필요 표시. references에는 chunkId, versionId, locator, sourceUrl, excerpt를 포함한다.

---

### 2.5 현장 체크리스트 및 누락 점검 (checklist)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/inspections/{targetId}/checklist` | 적용 양식·조건별 항목 조회 | — | templateId, revision, items, results |
| PUT | `/inspections/{targetId}/checklist` | 작성값 일괄 저장·임시저장 | results (itemId, value, version?) | results, missingItems |
| GET | `/inspections/{targetId}/checklist/missing` | 누락 점검 | — | missingItems, missingEvidence, needsReview |

연계: checklist_templates, checklist_items, checklist_results, evidences. 최초 적용 양식 버전은 고정한다. 신규 작성값은 version 생략, 기존 값은 version 필수. 일괄 저장은 원자적으로 처리한다. 필수 항목·사진 조건은 검증된 공식 규칙만 적용한다.

---

### 2.6 현장 사진·증빙 관리 (evidence, farmland)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/farmlands/search` | PNU·GPS 농경지 후보 조회 | pnu? 또는 longitude, latitude, accuracyM? | candidates, warnings |
| POST | `/farmlands` | 수동·외부 후보 농경지 등록 | externalId?, source?, address?, pnuList?, location? | farmlandId, geometry?, areaM2? |
| POST | `/inspections/{targetId}/evidences` | 사진 등록 | multipart: file, metadata | evidenceId, matchStatus, version |
| GET | `/inspections/{targetId}/evidences` | 사진 목록·묶음 제안 | — | items, groups |
| GET | `/evidences/{evidenceId}/file` | 원본 사진 조회 | — | 이미지 또는 단기 접근 URL |
| PATCH | `/evidences/{evidenceId}` | 설명·농경지 연결 확정/수정 | version, description?, category?, farmlandId?, reason? | evidenceId, matchStatus, version |
| POST | `/inspections/{targetId}/notes` | 현장 메모 등록 | id?, content | noteId, content, version |
| GET | `/inspections/{targetId}/notes` | 현장 메모 조회 | — | items |
| PATCH | `/notes/{noteId}` | 현장 메모 수정 | content, version | noteId, content, version |

연계: farmlands, farmland_parcels, farmland_match_histories, evidences, field_notes.

metadata: id?(오프라인 UUID), capturedAt?, location?, accuracyM?, description?, category?. 후보와 사진 묶음은 조회 시 계산하고 확정 연결 및 변경 이력만 저장한다. 단일 후보도 자동 제안(PROPOSED)이며 조사자가 확정한다. 후보의 외부 ID는 서버에서 재검증한다. 수동 농경지 location은 조사 대상 위치로 관리하며 farmlands에 Point 컬럼은 추가하지 않는다. 경계 부재 시에도 등록 가능. 파일 형식·크기 제한은 구현 전 확정.

---

### 2.7 AI 조사 기록 초안 (draft)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| POST | `/inspections/{targetId}/drafts` | AI 초안 생성 | — | draftId, originalContent, references, status, version |
| GET | `/inspections/{targetId}/drafts` | 초안 목록·근거 조회 | — | items (원본·수정본·근거) |
| PATCH | `/drafts/{draftId}` | 초안 수정·확인 | version, editedContent?, confirm? | draftId, status, version |

연계: drafts, draft_references, field_notes, checklist_results, evidences.

서버가 원본을 조회해 비식별 입력을 구성한다. references: fieldKey, sourceKind, sourceId, sourceSnapshot. AI 실패 시 원본은 유지하고 수동 검토 가능. 피해율·지원 여부는 AI가 확정하지 않는다.

---

### 2.8 최종 검토 및 문서 출력 (inspection, weather)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| POST | `/inspections/{targetId}/damage-rate/calculate` | 규칙 기반 피해율 계산 보조 | — | calculationStatus, suggestedDamageRate?, calculationBasis, missingConditions |
| POST | `/inspections/{targetId}/weather/refresh` | 기상·특보·홍수 참고자료 조회 | sources, from, to, stationIds? | records, warnings |
| GET | `/inspections/{targetId}/review` | 통합 검토 | — | target, checklist, missingItems, evidences, notes, drafts, weatherRecords, calculation, latestResult? |
| POST | `/inspections/{targetId}/results` | 최종 확정·새 결과 버전 | targetVersion, draftId?, cultivatedAreaM2, damagedAreaM2, finalDamageRate, content | resultId, revision, confirmedAt, status |
| GET | `/inspections/{targetId}/results` | 확정 결과·수정 이력 조회 | — | items |
| GET | `/inspections/{targetId}/results/{resultId}/pdf` | NDMS 입력 정리본 출력 | — | PDF 바이너리 |

연계: inspection_results, weather_records, inspection_targets.

계산 입력은 저장된 조사값에서 취득하고 확정 시 서버에서 재검증한다. 공식 규칙 미충족 시 DEFERRED, 피해율 참고값은 null. 확정 시 계산 근거·기상자료·지침 버전을 허용 범위에서 스냅샷으로 보존하고 조사 상태를 COMPLETED로 변경한다. 이전 확정본은 덮어쓰지 않는다. 확정 후 재조사 권한 및 상태 전환은 별도 확정 필요. 기상자료는 참고용이며 관측소 거리 자동 추천은 제외. sources: ASOS, AWS, WARNING, FLOOD_EVENT. PDF 양식은 공식 조사대장 확인 후 확정.

---

### 2.9 오프라인 저장 및 동기화 (sync)

**상태:** 설계 초안 (구현 전).

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/sync/bootstrap` | 오프라인 자료 사전 확보 | routeDate | targets, checklists, guidelineMetadata, serverTime |
| POST | `/sync` | 변경 기록 일괄 동기화 | operations | results |

연계: sync_logs 및 각 기록 테이블.

SQLite 대기열은 앱에서 관리. operations 항목: requestId, entityType, entityId, action, baseVersion?, payload. MVP 허용 대상은 체크리스트 작성값·현장 메모·조사 진행 상태·증빙 메타데이터로 제한한다. 사진 바이너리는 사진 등록 API로 먼저 전송하고 성공 후 관련 메타데이터를 동기화한다. 동일 조사자·requestId 중복 처리 방지, 개별 결과 SUCCESS/CONFLICT/FAILED 반환. 실패 항목은 앱에 유지하고 충돌은 사용자 확인 없이 덮어쓰지 않는다. 삭제·최종 확정은 온라인에서 처리하는 제안이다.

## 3. 대표 요청·응답 예시

모든 예시는 합성 데이터이며 실제 공식 산정 규칙이나 외부 API 결과가 아니다.

### 3.1 조사 대상 등록

`POST /api/v1/inspections`

```json
{
  "disasterEventId": "11111111-1111-4111-8111-111111111111",
  "reportedAddress": "경상남도 거제시 거제면 (예시)",
  "cropType": "RICE",
  "damageType": "FLOODING",
  "location": {"longitude": 128.59, "latitude": 34.85}
}
```

```json
{
  "targetId": "22222222-2222-4222-8222-222222222222",
  "status": "PENDING",
  "version": 1
}
```

### 3.2 경로 최적화

`POST /api/v1/routes/optimize`

```json
{
  "routeDate":"2026-11-27",
  "targetIds":["22222222-2222-4222-8222-222222222222"],
  "startLocation":{"longitude":128.6211,"latitude":34.8806},
  "endLocation":{"longitude":128.6211,"latitude":34.8806},
  "startTime":"09:00",
  "returnDeadline":"16:30",
  "breakMinutes":60,
  "plannedMinutes":20
}
```

응답 days 배열의 각 항목은 routeDate, points, distanceM, travelSeconds, estimatedReturnAt을 포함한다. points는 inspectionTargetId, visitOrder, estimatedArrivalAt, plannedMinutes를 포함한다. 실제 시간은 TMAP 응답과 휴식 조건으로 계산한다. 최적해 보장은 하지 않는다.

### 3.3 체크리스트 일괄 저장

`PUT /api/v1/inspections/{targetId}/checklist`

```json
{"results":[{"itemId":"33333333-3333-4333-8333-333333333333","value":1200,"version":1}]}
```

value 타입·단위는 적용 양식에서 검증한다. 응답 results는 id, itemId, value, version을 포함한다.

### 3.4 피해율 계산 보류

```json
{
  "calculationStatus": "DEFERRED",
  "suggestedDamageRate": null,
  "calculationBasis": null,
  "missingConditions": [
    "공식 산정 조건 확인 필요"
  ]
}
```

### 3.5 동기화 충돌

```json
{
  "results": [
    {
      "requestId": "44444444-4444-4444-8444-444444444444",
      "status": "CONFLICT",
      "errorCode": "VERSION_CONFLICT",
      "serverVersion": 3
    }
  ]
}
```

## 4. 공통 응답 및 오류

### 4.1 성공 응답

응답 DTO를 JSON으로 직접 반환한다. 별도의 data 객체로 감싸지 않는다.

목록 응답은 items, page, size, totalElements를 포함한다. 204 및 바이너리 응답은 예외로 처리한다.

### 4.2 오류 응답

현재 인증 구현은 Spring Security 기본 오류 처리 및 ResponseStatusException을 사용한다. 별도의 공통 오류 DTO나 사용자 정의 `code` 필드는 아직 적용하지 않았다. 오류 본문 형식과 실제 상태 코드는 실패 테스트에서 확인한다.

내부 예외 정보, 개인정보, 인증 토큰 및 비밀키는 오류 응답에 노출하지 않는다.

### 4.3 HTTP 상태 및 오류 코드 (후속 설계안)

아래 코드는 향후 공통 오류 처리 도입 시 검토할 제안이며 현재 응답 계약이 아니다.

| HTTP | 오류 코드 | 의미 |
|---|---|---|
| 400 | INVALID_REQUEST | 요청 형식·값 오류 |
| 401 | UNAUTHENTICATED | 인증 실패·만료 |
| 403 | FORBIDDEN | 권한 부족 |
| 404 | NOT_FOUND | 조회 대상 없음 |
| 409 | VERSION_CONFLICT | 수정 버전 충돌 |
| 409 | INVALID_STATE | 상태 전환 불가 |
| 413 | FILE_TOO_LARGE | 파일 크기 초과 |
| 415 | UNSUPPORTED_MEDIA_TYPE | 지원하지 않는 파일 |
| 422 | MISSING_REQUIRED_DATA | 확정에 필요한 자료 부족 |
| 429 | RATE_LIMITED | 호출 제한 |
| 502 | EXTERNAL_API_ERROR | 외부 응답 오류 |
| 503 | SERVICE_UNAVAILABLE | 외부 서비스 또는 AI 장애 |
| 504 | EXTERNAL_TIMEOUT | 외부 호출 시간 초과 |

## 5. 내부 API (Spring Boot → FastAPI)

앱에 직접 노출하지 않는다. 서비스 인증 및 내부 네트워크 접근 제한 적용. 아래 경로도 제안이다.

| Method | URL | 기능 | 요청 | 응답 |
|---|---|---|---|---|
| GET | `/health` | AI 서버 상태 | — | status |
| POST | `/internal/v1/guidelines/query` | RAG 질의 | question, cropType, damageType, applicableDate | answer, references, needsReview |
| POST | `/internal/v1/drafts/generate` | 기록 구조화 | notes, checklistResults, evidenceDescriptions, schemaVersion | content, references, warnings |

Spring Boot가 인증·권한·업무 데이터 저장을 담당한다. FastAPI는 검색·생성 결과를 반환하며 최종 조사 결과를 직접 확정하지 않는다. 외부 AI 전송 전 개인정보를 제거한다.

## 6. 외부 API 연계

| 연계 | 담당 도메인 | 검증 및 구현 원칙 |
|---|---|---|
| FarmMap WMS/WFS·PNU·GPS·토양검정 | farmland | 실제 응답 매핑, 좌표 변환, 경계 부재 처리 및 저장 정책 검증 |
| TMAP 경로·최적화·길안내 | route | 복귀 조건, 호출량, 경유지 제한, 실제 차량 접근 위치 검증 |
| ASOS·AWS·특보 | weather | 관측소 식별정보 및 시각 표시, 결측 처리 |
| 침수 위험지역 시공간 데이터 | weather | 홍수·댐방류 참고자료; 실제 접근 검증 필요 |
| 생성형 AI | guideline, draft | 근거 확인, 비식별화, 오류 대응 |

외부 API 원문 요청·응답은 별도 Client 테스트에서 확정한다. 인증키는 서버에서 관리한다(지도 SDK의 공개용 제한 키는 별도 정책 확인). 외부 자료 보관은 허용 범위에서만 수행한다.

## 7. 구현 전 확인 사항

- 내 정보 조회 및 인증 실패 테스트, 지자체별 권한·계정 배정 정책 검증.
- 공통 오류 응답 형식 및 오류 코드 적용 여부 확정.
- ERD의 공식 조사대장 필드, 체크리스트·사진 필수 조건, 피해율 규칙 확정.
- 동기화 중복 요청의 결과 재현 및 요청 본문 동일성 검증을 위한 sync_logs 추가 필드 필요 여부 검토. 현재 ERD는 응답 스냅샷을 보관하지 않는다.
- 사진 그룹 확정은 개별 사진의 농경지 연결로 처리하는 제안. 별도 그룹 저장 기능은 현재 ERD에 없다.
- 경로 일정 동시 수정 제어, 확정 후 재조사 정책, 외부 자료 저장 허용 범위 검토.
- PDF 양식, 파일 제한, 응답 DTO 세부 필드와 enum, AI 출력 스키마 확정.
- 실제 구현 후 OpenAPI/Swagger와 계약 테스트로 검증.

## 8. 근거 및 변경 이력

- function.md v0.5.1 및 기존 기능명세 v0.4.
- ERD_v0.3.md §4–8.
- v0.1: 기능별 REST 계약 초안.
- v0.2: 실제 인증 DTO 및 정책 반영, 로그아웃 API 제외, 응답 예시 정합성 수정, 구현 상태 구분. 나머지 업무 API 계약은 기존 설계 유지.

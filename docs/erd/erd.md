# 피해잇다 통합 ERD 명세서
> v0.3 설계 초안 · 2026-11-25 · 기준: FUNCTION_SPEC_v0.4.md
## 1. 설계 범위
집중호우로 인한 벼 침수 MVP. PostgreSQL + PostGIS, RAG 검색용 pgvector(차원 미확정), 모바일 SQLite는 별도 로컬 모델로 구현한다. 아래 테이블 및 컬럼은 기능명세서에서 도출한 설계 제안이며 공식 조사대장 컬럼을 확정한 것은 아니다.
## 2. 전체 테이블 목록
| 도메인 | 테이블 | 설명 |
|---|---|---|
| investigator | `investigators` | 현장조사자 |
| inspection | `disaster_events` | 재해 사건 |
| farmland | `farmers` | 피해 농가 |
| farmland | `farmlands` | 농경지 |
| farmland | `farmland_parcels` | 농경지 지번 매핑 |
| inspection | `inspection_targets` | 피해 조사 대상 |
| route | `inspection_routes` | 일별 조사 일정 |
| route | `route_points` | 일정별 방문 대상 |
| guideline | `guidelines` | 공식 지침 |
| guideline | `guideline_versions` | 공식 지침 버전 |
| guideline | `guideline_chunks` | 지침 검색 자료 |
| checklist | `checklist_templates` | 체크리스트 양식 |
| checklist | `checklist_items` | 체크리스트 항목 |
| checklist | `checklist_results` | 체크리스트 작성값 |
| evidence | `field_notes` | 현장 메모 |
| evidence | `evidences` | 사진 및 증빙 |
| farmland | `farmland_match_histories` | 사진 농경지 연결 이력 |
| draft | `drafts` | AI 조사 기록 초안 |
| draft | `draft_references` | AI 초안 근거 |
| weather | `weather_records` | 기상·재난 참고자료 |
| inspection | `inspection_results` | 최종 조사 결과 |
| sync | `sync_logs` | 동기화 처리 이력 |

## 3. 전체 통합 ERD
전체 테이블을 한 그림에 표시한다. 가독성을 위해 컬럼은 다음 절에 분리한다. `||`는 필수 부모, `o|`는 선택 부모, `o{`는 자식 0개 이상이다.
```mermaid
erDiagram
    direction LR
    investigators["현장조사자 (investigators)"]
    disaster_events["재해 사건 (disaster_events)"]
    farmers["피해 농가 (farmers)"]
    farmlands["농경지 (farmlands)"]
    farmland_parcels["농경지 지번 매핑 (farmland_parcels)"]
    inspection_targets["피해 조사 대상 (inspection_targets)"]
    inspection_routes["일별 조사 일정 (inspection_routes)"]
    route_points["일정별 방문 대상 (route_points)"]
    guidelines["공식 지침 (guidelines)"]
    guideline_versions["공식 지침 버전 (guideline_versions)"]
    guideline_chunks["지침 검색 자료 (guideline_chunks)"]
    checklist_templates["체크리스트 양식 (checklist_templates)"]
    checklist_items["체크리스트 항목 (checklist_items)"]
    checklist_results["체크리스트 작성값 (checklist_results)"]
    field_notes["현장 메모 (field_notes)"]
    evidences["사진 및 증빙 (evidences)"]
    farmland_match_histories["사진 농경지 연결 이력 (farmland_match_histories)"]
    drafts["AI 조사 기록 초안 (drafts)"]
    draft_references["AI 초안 근거 (draft_references)"]
    weather_records["기상·재난 참고자료 (weather_records)"]
    inspection_results["최종 조사 결과 (inspection_results)"]
    sync_logs["동기화 처리 이력 (sync_logs)"]
    farmlands ||--o{ farmland_parcels : "farmland_id"
    disaster_events ||--o{ inspection_targets : "disaster_event_id"
    investigators ||--o{ inspection_targets : "investigator_id"
    farmers o|--o{ inspection_targets : "farmer_id"
    farmlands o|--o{ inspection_targets : "farmland_id"
    investigators ||--o{ inspection_routes : "investigator_id"
    inspection_routes ||--o{ route_points : "route_id"
    inspection_targets ||--o{ route_points : "inspection_target_id"
    guidelines ||--o{ guideline_versions : "guideline_id"
    guideline_versions ||--o{ guideline_chunks : "guideline_version_id"
    checklist_templates ||--o{ checklist_items : "template_id"
    guideline_chunks o|--o{ checklist_items : "guideline_chunk_id"
    inspection_targets ||--o{ checklist_results : "inspection_target_id"
    checklist_items ||--o{ checklist_results : "item_id"
    inspection_targets ||--o{ field_notes : "inspection_target_id"
    inspection_targets ||--o{ evidences : "inspection_target_id"
    farmlands o|--o{ evidences : "farmland_id"
    evidences ||--o{ farmland_match_histories : "evidence_id"
    farmlands o|--o{ farmland_match_histories : "previous_farmland_id"
    farmlands o|--o{ farmland_match_histories : "new_farmland_id"
    investigators ||--o{ farmland_match_histories : "investigator_id"
    inspection_targets ||--o{ drafts : "inspection_target_id"
    investigators o|--o{ drafts : "confirmed_by"
    drafts ||--o{ draft_references : "draft_id"
    inspection_targets ||--o{ weather_records : "inspection_target_id"
    inspection_targets ||--o{ inspection_results : "inspection_target_id"
    drafts o|--o{ inspection_results : "draft_id"
    investigators o|--o{ inspection_results : "confirmed_by"
    investigators ||--o{ sync_logs : "investigator_id"
    checklist_templates o|--o{ inspection_targets : "checklist_template_id"
```

## 4. 테이블 상세 명세
PK: 기본키 / FK: 외래키 / NN: NOT NULL / UQ: UNIQUE / NULL: 선택값. 복합 UQ는 괄호에 표시한다. 모든 ID는 UUID, 시간은 TIMESTAMPTZ(일정 시각은 한국 현지 TIME), 공간 좌표는 EPSG:4326을 사용한다.
### 4.1 현장조사자 (investigators)
도메인: `investigator`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `employee_no` | `VARCHAR(50)` | NN, UQ(organization, employee_no) | 기관 내 식별번호 |
| `name` | `VARCHAR(100)` | NN | 이름 |
| `organization` | `VARCHAR(100)` | NN | 소속 기관 |
| `role` | `VARCHAR(20)` | NN | 권한 |
| `active` | `BOOLEAN` | NN | 활성 여부 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.2 재해 사건 (disaster_events)
도메인: `inspection`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `name` | `VARCHAR(200)` | NN | 사건명 |
| `disaster_type` | `VARCHAR(30)` | NN | 재해 유형 |
| `organization` | `VARCHAR(100)` | NN | 관할 기관 |
| `started_at` | `TIMESTAMPTZ` | NN | 발생 시작 |
| `ended_at` | `TIMESTAMPTZ` | NULL | 발생 종료 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.3 피해 농가 (farmers)
도메인: `farmland`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `organization` | `VARCHAR(100)` | NN | 관할 기관 |
| `name` | `VARCHAR(100)` | NN | 농가명 또는 성명 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.4 농경지 (farmlands)
도메인: `farmland`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `organization` | `VARCHAR(100)` | NN | 관할 기관 |
| `external_id` | `VARCHAR(100)` | NULL | 외부 농경지 식별자 |
| `source` | `VARCHAR(30)` | NULL | 경계 출처 |
| `address` | `TEXT` | NULL | 지번 주소 |
| `land_type` | `VARCHAR(30)` | NULL | 논·밭 등 |
| `area_m2` | `NUMERIC(14,2)` | NULL | 참고 면적 |
| `geometry` | `geometry(MultiPolygon,4326)` | NULL | 참고 경계 |
| `source_at` | `TIMESTAMPTZ` | NULL | 자료 기준 시각 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.5 농경지 지번 매핑 (farmland_parcels)
도메인: `farmland`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `farmland_id` | `UUID` | NN, FK farmlands | 농경지 |
| `pnu` | `CHAR(19)` | NN, UQ(farmland_id,pnu) | 필지고유번호 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.6 피해 조사 대상 (inspection_targets)
도메인: `inspection`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `disaster_event_id` | `UUID` | NN, FK disaster_events | 재해 사건 |
| `investigator_id` | `UUID` | NN, FK investigators | 담당 조사자 |
| `farmer_id` | `UUID` | NULL, FK farmers | 피해 농가 |
| `farmland_id` | `UUID` | NULL, FK farmlands | 확정 농경지 |
| `reported_address` | `TEXT` | NN | 신고 지번 |
| `reported_pnu` | `CHAR(19)` | NULL | 신고 PNU |
| `crop_type` | `VARCHAR(30)` | NN | 작물 (MVP 벼) |
| `damage_type` | `VARCHAR(30)` | NN | 피해 유형 (MVP 침수) |
| `location` | `geometry(Point,4326)` | NULL | 조사 위치 |
| `access_location` | `geometry(Point,4326)` | NULL | 차량 접근 위치 |
| `status` | `VARCHAR(20)` | NN | PENDING / IN_PROGRESS / COMPLETED |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |
| `checklist_template_id` | `UUID` | NULL, FK checklist_templates | 적용 양식 버전 |

### 4.7 일별 조사 일정 (inspection_routes)
도메인: `route`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `investigator_id` | `UUID` | NN, FK investigators | 조사자 |
| `route_date` | `DATE` | NN, UQ(investigator_id,route_date) | 조사일 |
| `start_location` | `geometry(Point,4326)` | NN | 출발 위치 |
| `end_location` | `geometry(Point,4326)` | NN | 복귀 위치 |
| `start_time` | `TIME` | NN | 출발 예정 시각 |
| `return_deadline` | `TIME` | NN | 복귀 제한 |
| `break_minutes` | `INTEGER` | NN | 휴식 시간 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.8 일정별 방문 대상 (route_points)
도메인: `route`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `route_id` | `UUID` | NN, FK inspection_routes | 일정 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `visit_order` | `INTEGER` | NN, UQ(route_id,visit_order) | 방문 순서 |
| `planned_minutes` | `INTEGER` | NN | 조사 예상 시간 |
| `visit_status` | `VARCHAR(20)` | NN | PLANNED / VISITED / DEFERRED |
| `visited_at` | `TIMESTAMPTZ` | NULL | 실제 방문 시각 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.9 공식 지침 (guidelines)
도메인: `guideline`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `title` | `TEXT` | NN | 문서명 |
| `issuer` | `TEXT` | NN | 발행 기관 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.10 공식 지침 버전 (guideline_versions)
도메인: `guideline`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `guideline_id` | `UUID` | NN, FK guidelines | 지침 |
| `revision` | `VARCHAR(100)` | NN, UQ(guideline_id,revision) | 개정 식별자 |
| `effective_date` | `DATE` | NULL | 시행일 |
| `source_url` | `TEXT` | NN | 원문 출처 |
| `verified` | `BOOLEAN` | NN | 검증 여부 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.11 지침 검색 자료 (guideline_chunks)
도메인: `guideline`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `guideline_version_id` | `UUID` | NN, FK guideline_versions | 지침 버전 |
| `locator` | `TEXT` | NN | 조항·페이지 |
| `content` | `TEXT` | NN | 검색 본문 |
| `metadata` | `JSONB` | NN | 작물·피해 유형 등 |
| `embedding` | `vector` | NULL | 임베딩 (차원 미확정) |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.12 체크리스트 양식 (checklist_templates)
도메인: `checklist`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `name` | `TEXT` | NN | 양식명 |
| `crop_type` | `VARCHAR(30)` | NN | 작물 |
| `damage_type` | `VARCHAR(30)` | NN | 피해 유형 |
| `revision` | `INTEGER` | NN | 양식 버전 |
| `active` | `BOOLEAN` | NN | 사용 여부 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.13 체크리스트 항목 (checklist_items)
도메인: `checklist`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `template_id` | `UUID` | NN, FK checklist_templates | 양식 |
| `guideline_chunk_id` | `UUID` | NULL, FK guideline_chunks | 근거 |
| `item_key` | `VARCHAR(80)` | NN, UQ(template_id,item_key) | 항목 코드 |
| `label` | `TEXT` | NN | 항목명 |
| `value_type` | `VARCHAR(20)` | NN | 입력 유형 |
| `required` | `BOOLEAN` | NN | 필수 여부 |
| `condition_rule` | `JSONB` | NULL | 검증된 표시 조건 |
| `sort_order` | `INTEGER` | NN | 표시 순서 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.14 체크리스트 작성값 (checklist_results)
도메인: `checklist`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `item_id` | `UUID` | NN, FK checklist_items | 항목 |
| `value` | `JSONB` | NULL | 입력값 |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.15 현장 메모 (field_notes)
도메인: `evidence`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `content` | `TEXT` | NN | 원본 메모 |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.16 사진 및 증빙 (evidences)
도메인: `evidence`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `farmland_id` | `UUID` | NULL, FK farmlands | 사진 연결 농경지 |
| `object_key` | `TEXT` | NN, UQ | 파일 저장 키 |
| `captured_at` | `TIMESTAMPTZ` | NULL | 촬영 시각 |
| `location` | `geometry(Point,4326)` | NULL | 촬영 GPS |
| `accuracy_m` | `NUMERIC(10,2)` | NULL | GPS 정확도 |
| `description` | `TEXT` | NULL | 사진 설명 |
| `category` | `VARCHAR(30)` | NULL | 증빙 유형 |
| `match_status` | `VARCHAR(20)` | NN | PENDING / PROPOSED / CONFIRMED |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.17 사진 농경지 연결 이력 (farmland_match_histories)
도메인: `farmland`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `evidence_id` | `UUID` | NN, FK evidences | 사진 |
| `previous_farmland_id` | `UUID` | NULL, FK farmlands | 이전 연결 |
| `new_farmland_id` | `UUID` | NULL, FK farmlands | 변경 연결 |
| `investigator_id` | `UUID` | NN, FK investigators | 확인자 |
| `reason` | `TEXT` | NULL | 변경 사유 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.18 AI 조사 기록 초안 (drafts)
도메인: `draft`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `original_content` | `JSONB` | NN | 생성 원본 |
| `edited_content` | `JSONB` | NULL | 수정 내용 |
| `input_snapshot` | `JSONB` | NN | 생성 당시 비식별 입력 |
| `status` | `VARCHAR(20)` | NN | GENERATED / EDITED / CONFIRMED |
| `confirmed_by` | `UUID` | NULL, FK investigators | 확인자 |
| `confirmed_at` | `TIMESTAMPTZ` | NULL | 확인 시각 |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.19 AI 초안 근거 (draft_references)
도메인: `draft`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `draft_id` | `UUID` | NN, FK drafts | 초안 |
| `field_key` | `VARCHAR(100)` | NN | 초안 항목 |
| `source_kind` | `VARCHAR(20)` | NN | NOTE / CHECKLIST / EVIDENCE / GUIDELINE |
| `source_id` | `UUID` | NN | 원본 식별자 (다형 참조) |
| `source_snapshot` | `JSONB` | NN | 생성 당시 근거 발췌 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.20 기상·재난 참고자료 (weather_records)
도메인: `weather`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `source` | `VARCHAR(30)` | NN | ASOS / AWS / WARNING / FLOOD_EVENT |
| `external_id` | `VARCHAR(100)` | NULL | 관측소·특보·이벤트 식별자 |
| `observed_at` | `TIMESTAMPTZ` | NULL | 관측·발표 시각 |
| `ended_at` | `TIMESTAMPTZ` | NULL | 종료 시각 |
| `content` | `JSONB` | NN | 출처별 참고값 및 단위 |
| `source_url` | `TEXT` | NULL | 출처 |
| `fetched_at` | `TIMESTAMPTZ` | NN | 조회 시각 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.21 최종 조사 결과 (inspection_results)
도메인: `inspection`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `inspection_target_id` | `UUID` | NN, FK inspection_targets | 조사 대상 |
| `draft_id` | `UUID` | NULL, FK drafts | 참고 초안 |
| `revision` | `INTEGER` | NN, UQ(inspection_target_id,revision) | 결과 버전 |
| `cultivated_area_m2` | `NUMERIC(14,2)` | NULL | 재배 면적 |
| `damaged_area_m2` | `NUMERIC(14,2)` | NULL | 피해 면적 |
| `suggested_damage_rate` | `NUMERIC(5,2)` | NULL | 규칙 계산 참고값 |
| `final_damage_rate` | `NUMERIC(5,2)` | NULL | 조사자 확정 피해율 |
| `calculation_status` | `VARCHAR(20)` | NN | CALCULATED / DEFERRED / NOT_RUN |
| `calculation_basis` | `JSONB` | NULL | 규칙 버전·입력·근거 조항 또는 보류 이유 |
| `content` | `JSONB` | NN | 최종 조사 내용 및 참고자료 스냅샷 |
| `confirmed_by` | `UUID` | NULL, FK investigators | 확정자 |
| `confirmed_at` | `TIMESTAMPTZ` | NULL | 확정 시각 |
| `version` | `BIGINT` | NN | 동시 수정 제어 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

### 4.22 동기화 처리 이력 (sync_logs)
도메인: `sync`

| 컬럼명 | 타입 | 제약조건 | 설명 |
|---|---|---|---|
| `id` | `UUID` | PK | 고유 식별자 |
| `investigator_id` | `UUID` | NN, FK investigators | 조사자 |
| `request_id` | `UUID` | NN, UQ(investigator_id,request_id) | 중복 방지 키 |
| `entity_type` | `VARCHAR(50)` | NN | 동기화 대상 종류 |
| `entity_id` | `UUID` | NN | 대상 식별자 (다형 참조) |
| `status` | `VARCHAR(20)` | NN | SUCCESS / CONFLICT / FAILED |
| `error_code` | `VARCHAR(50)` | NULL | 오류 코드 |
| `created_at` | `TIMESTAMPTZ` | NN | 생성 시각 |
| `updated_at` | `TIMESTAMPTZ` | NN | 수정 시각 |

## 5. 테이블 관계 및 업무 규칙
| 관계 | 의미 |
|---|---|
| 재해 사건 → 조사 대상 | 한 사건에 여러 조사 대상 |
| 조사자 → 조사 대상 | 담당자별 업무 관리 |
| 농가·농경지 → 조사 대상 | 여러 조사 건에서 재사용; 미확정 농경지는 NULL |
| 농경지 → 지번 매핑 | 복수 PNU 허용; PNU 단독 UNIQUE 금지 |
| 조사 대상 → 체크리스트·메모·사진·초안·결과 | 조사 건 중심 기록 관리 |
| 일정 → 방문 대상 | 날짜별 방문 순서 및 이월 관리 |
| 지침 → 버전 → 청크 | 과거 근거 보존 |
| 조사 대상 → 기상자료 | 참고자료만 연결 |

## 6. 인덱스 및 무결성
- 모든 FK에 조회용 인덱스를 검토하고, 복합 UNIQUE와 중복되는 인덱스는 만들지 않는다.
- inspection_targets(investigator_id,status), inspection_targets(disaster_event_id), farmland_parcels(pnu), weather_records(inspection_target_id,observed_at).
- farmlands.geometry, inspection_targets.location, evidences.location에 GiST 인덱스. 거리·면적은 geography 또는 적절한 투영 좌표계 사용.
- checklist_results(inspection_target_id,item_id), route_points(route_id,inspection_target_id)에 UNIQUE 추가.
- 면적·GPS 정확도·휴식시간은 0 이상, 방문 순서와 버전은 양수, 피해율은 0~100, 피해면적은 재배면적 이하.
- 동일 기관의 조사자·사건·농가·농경지만 연결하도록 서비스에서 검증하고 DB 복합 FK 적용 여부 검토.
- 확정 결과는 수정 시 새 revision 생성; 이전 확정본 보존. 최종 결과와 참조 초안은 동일 조사 대상이어야 한다.
- 체크리스트 양식은 사용 후 불변 버전으로 보존. 조사 대상에 적용할 양식 버전은 checklist_template_id로 고정한다.
- 다형 참조(draft_references.source_id, sync_logs.entity_id)는 일반 FK가 아니므로 서비스에서 종류·대상·권한을 검증한다.
- 원본 사진 및 확정 기록은 임의 삭제하지 않으며 외부 데이터는 보관 허용 범위 내에서만 저장한다.

## 7. 기능명세 대비 설계 결정
| 기능 | 설계 |
|---|---|
| 인증 | 조사자 정보만 저장; Mock 인증·토큰 저장 방식 미확정 |
| 조사 관리 | MVP는 조사 대상 자체를 업무 단위로 사용; 별도 inspections, damage_types 테이블 생략 |
| 경로 | 자체 일정·방문 상태 저장; TMAP 경로 좌표·거리·시간은 정책 확인 전 영속 저장하지 않음 |
| 기준 안내 | 지침 버전과 청크 저장; 질의응답 이력 저장은 필수 기능 아님 |
| 체크리스트 | 양식·항목·작성값 분리; 조건 및 필수 여부는 공식 검증 후 등록 |
| 사진 | 후보·사진 묶음은 조회 시 계산; 확정 연결 및 변경 이력 저장 |
| AI 초안 | 생성 원본과 수정본 및 항목별 근거 분리 |
| 최종 검토 | 계산 참고값과 확정값 분리; 결과 버전 보존; PDF는 확정본으로 생성, 별도 파일 테이블은 보류 |
| 기상 | ASOS·AWS·특보·홍수 이벤트를 출처별 JSONB로 통합; 관측소 자동 추천 제외 |
| 동기화 | UUID·version·요청 ID로 중복 및 충돌 관리; SQLite 대기열은 모바일 설계에서 정의 |

## 8. 구현 전 확인 사항
- [ ] 신고 원천 및 복수 농경지·복수 조사자 배정 필요 여부
- [ ] 공식 조사대장 필수 컬럼과 벼 침수 산정 규칙·지침 적용 시점
- [ ] FarmMap 식별자·좌표계·WFS 및 저장 정책
- [ ] 기상·특보·홍수 이벤트 실제 응답 및 저장 정책
- [ ] 인증 방식, 기관 식별 및 권한 정책
- [ ] RAG 임베딩 모델·차원 및 인덱스
- [ ] 동기화 충돌·삭제 정책과 PDF 출력 양식
- [ ] 통합 ERD 검토 후 API 명세 작성

## 9. 근거
- FUNCTION_SPEC_v0.4.md §1–7 (직접 기준).
- 상세기획서 및 OpenAPI 데이터 활용 명세서는 기능명세서에 반영된 범위를 따른다.

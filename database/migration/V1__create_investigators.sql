-- 현장조사자 테이블 생성
CREATE TABLE investigators (

    -- 조사자 고유 식별자 (JPA에서 UUID 자동 생성)
    id UUID PRIMARY KEY,

    -- 조사자 사번 또는 기관 내부 식별번호
    employee_no VARCHAR(50) NOT NULL,

    -- 조사자 이름
    name VARCHAR(100) NOT NULL,

    -- 소속 기관
    organization VARCHAR(100) NOT NULL,

    -- 사용자 권한
    role VARCHAR(20) NOT NULL,

    -- 계정 활성화 여부
    active BOOLEAN NOT NULL DEFAULT TRUE,

    -- 생성 시각 (JPA Auditing에서 관리)
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    -- 최종 수정 시각 (JPA Auditing에서 관리)
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    -- 동일 기관 내 식별번호 중복 방지
    CONSTRAINT uk_investigator_organization_employee_no
        UNIQUE (organization, employee_no)
);
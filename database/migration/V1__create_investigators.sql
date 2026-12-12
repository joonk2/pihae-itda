-- ==================================================
-- 조사자 테이블 (investigators)
-- 사전 등록된 현장조사자의 계정 및 소속 정보 관리
-- 회원가입 없이 관리자가 사전에 계정을 등록한다.
-- ==================================================

CREATE TABLE investigators (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),  -- 조사자 고유 식별자
    login_id     VARCHAR(50) NOT NULL UNIQUE,                 -- 로그인 아이디
    password     VARCHAR(255) NOT NULL,                       -- BCrypt 해시 비밀번호
    name         VARCHAR(100) NOT NULL,                       -- 조사자 이름
    organization VARCHAR(100) NOT NULL,                       -- 소속 기관
    role         VARCHAR(20) NOT NULL DEFAULT 'INVESTIGATOR', -- 사용자 권한
    active       BOOLEAN NOT NULL DEFAULT TRUE,               -- 계정 활성 여부
    created_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, -- 생성 일시
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP  -- 수정 일시
);
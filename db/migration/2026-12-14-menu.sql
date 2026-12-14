-- 메뉴관리 도입에 따른 기존 DB 변경 (한 번만 실행).
-- 새로 만드는 DB 는 schema.sql 에 최종 상태가 들어 있으므로 이 파일이 필요 없다.
--
-- 실행 순서 — 반드시 이 파일을 schema.sql 보다 "먼저" 돌린다.
-- schema.sql 의 COMMENT ON COLUMN cmn_user.auth_cd 가 이 파일이 만든 컬럼을 참조하기 때문이다.
--   psql -U ldhproject -d ldhproject -f backend/db/migration/2026-12-14-menu.sql
--   psql -U ldhproject -d ldhproject -f backend/src/main/resources/db/schema.sql
--
-- 이 파일은 단독으로 돌아가도록 cmn_authority 생성·기본권한 등록까지 포함한다.

-- cmn_user.auth_cd 가 참조할 권한 테이블 (schema.sql 과 같은 정의)
CREATE TABLE IF NOT EXISTS cmn_authority (
    auth_cd VARCHAR(30)              NOT NULL,
    auth_nm VARCHAR(100)             NOT NULL,
    auth_dc VARCHAR(300),
    use_yn  CHAR(1)                  NOT NULL DEFAULT 'Y',
    reg_dt  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt  TIMESTAMP WITH TIME ZONE,
    CONSTRAINT pk_cmn_authority PRIMARY KEY (auth_cd)
);

INSERT INTO cmn_authority (auth_cd, auth_nm, auth_dc)
SELECT 'ADMIN', '관리자', '시스템 전체 관리 권한'
 WHERE NOT EXISTS (SELECT 1 FROM cmn_authority WHERE auth_cd = 'ADMIN');

INSERT INTO cmn_authority (auth_cd, auth_nm, auth_dc)
SELECT 'USER', '일반사용자', '일반 업무 사용 권한'
 WHERE NOT EXISTS (SELECT 1 FROM cmn_authority WHERE auth_cd = 'USER');

-- 사용자에게 권한을 부여하기 위한 컬럼
ALTER TABLE cmn_user ADD COLUMN IF NOT EXISTS auth_cd VARCHAR(30);

COMMENT ON COLUMN cmn_user.auth_cd IS '권한 코드';

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_cmn_user_authority') THEN
        ALTER TABLE cmn_user
            ADD CONSTRAINT fk_cmn_user_authority
            FOREIGN KEY (auth_cd) REFERENCES cmn_authority (auth_cd);
    END IF;
END
$$;

-- 권한이 없는 기존 계정에 기본 권한을 준다. 이미 권한이 있는 계정은 건드리지 않는다.
UPDATE cmn_user SET auth_cd = 'USER' WHERE auth_cd IS NULL;

-- 아이디 찾기·비밀번호 재설정용 스키마 변경 (2026-12-18)
--
-- 2026-12-18-signup.sql 다음에, schema.sql 보다 **먼저** 한 번 실행한다.
-- 혼자 돌아가도 되게 작성했다.
--   & "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U ldhproject -d ldhproject \
--       -f C:\ldhProject\backend\db\migration\2026-12-18-account-recovery.sql
--
-- 하는 일
--   cmn_email_auth 에 인증 목적(purpose) 컬럼을 더한다.
--   가입용으로 받은 코드를 비밀번호 재설정에 쓰지 못하게 막으려는 것이다.
--   이미 있는 행은 전부 가입용이므로 기본값 'SIGNUP' 을 넣는다.
-- 기존 데이터는 지우지 않는다.

ALTER TABLE cmn_email_auth
    ADD COLUMN IF NOT EXISTS purpose VARCHAR(20) NOT NULL DEFAULT 'SIGNUP';

COMMENT ON COLUMN cmn_email_auth.purpose IS '인증 목적 (SIGNUP:회원가입, FIND_ID:아이디찾기, RESET_PW:비밀번호재설정)';

-- 목적별로 가장 최근 건을 찾으므로 인덱스도 목적을 포함한다.
DROP INDEX IF EXISTS ix_cmn_email_auth_email;
CREATE INDEX IF NOT EXISTS ix_cmn_email_auth_email ON cmn_email_auth (email, purpose);

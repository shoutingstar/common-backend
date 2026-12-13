-- 애플리케이션 기동 시 자동 적용된다(spring.sql.init).
-- psql 로 직접 적용할 수도 있다:
--   psql -U ldhproject -d ldhproject -f backend/src/main/resources/db/schema.sql
--
-- 테이블 정의는 여기에 추가한다.
-- 테이블명만 승인받은 뒤 작성하고, 모든 컬럼에 COMMENT ON COLUMN 으로 한글명을 단다 (CLAUDE.md 4항).

-- 아직 테이블이 없다. Spring 은 비어 있는 스크립트를 거부하므로 자리만 채워 둔다.
-- 첫 DDL 을 추가할 때 아래 한 줄은 지운다.
SELECT 1;

-- ---------------------------------------------------------------------------
-- 공지사항: 공지유형(일반·긴급)과 메인화면 팝업
--
-- 이미 돌고 있는 DB 에 적용하는 변경이다. schema.sql 보다 먼저 실행한다.
-- 여러 번 돌려도 안전하다. 칸만 더하므로 지워지는 값은 없다.
-- 지금까지 쓴 글은 모두 일반 공지이고 팝업이 아닌 것으로 남는다.
--
--   psql -U ldhproject -d ldhproject -f db/migration/2026-12-25-notice-popup.sql
-- ---------------------------------------------------------------------------

BEGIN;

ALTER TABLE cmn_bbs ADD COLUMN IF NOT EXISTS ntc_ty_cd     VARCHAR(2) NOT NULL DEFAULT '01';
ALTER TABLE cmn_bbs ADD COLUMN IF NOT EXISTS popup_yn      CHAR(1)    NOT NULL DEFAULT 'N';
ALTER TABLE cmn_bbs ADD COLUMN IF NOT EXISTS popup_bgng_de DATE;
ALTER TABLE cmn_bbs ADD COLUMN IF NOT EXISTS popup_end_de  DATE;

COMMENT ON COLUMN cmn_bbs.ntc_ty_cd     IS '공지유형코드 (01:일반, 02:긴급, 공지사항만 쓴다)';
COMMENT ON COLUMN cmn_bbs.popup_yn      IS '메인화면 팝업 여부 (Y/N, 공지사항만 쓴다)';
COMMENT ON COLUMN cmn_bbs.popup_bgng_de IS '팝업 시작일 (팝업이 아니면 NULL)';
COMMENT ON COLUMN cmn_bbs.popup_end_de  IS '팝업 종료일 (이날까지 띄운다, 팝업이 아니면 NULL)';

COMMIT;

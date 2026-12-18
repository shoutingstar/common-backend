-- 마이페이지: 프로필 사진 경로 컬럼 추가
-- 기존 행에는 NULL 이 들어가므로 데이터에 영향이 없다.
-- 사진 파일 자체는 app.upload.root 폴더에 두고, 여기에는 그 폴더 기준 상대경로만 넣는다.

ALTER TABLE cmn_user
    ADD COLUMN IF NOT EXISTS profl_img_path VARCHAR(300);

COMMENT ON COLUMN cmn_user.profl_img_path IS '프로필 사진 경로 (업로드 루트 기준 상대경로, 없으면 NULL)';

package com.ldh.backend.cmn;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.ActiveProfiles;

/**
 * 모든 컬럼에 한글 코멘트가 달려 있는지 검사한다 (CLAUDE.md 4항).
 *
 * schema.sql 을 OS 기본 인코딩으로 읽으면 한글이 깨지므로
 * spring.sql.init.encoding=UTF-8 설정이 살아 있는지도 함께 지켜 준다.
 */
@SpringBootTest
@ActiveProfiles("h2")
class SchemaCommentTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @ParameterizedTest
    @ValueSource(strings = { "CMN_USER", "CMN_AUTH_TOKEN", "CMN_EMAIL_AUTH", "CMN_AUTHORITY",
            "CMN_PROGRAM", "CMN_MENU", "CMN_MENU_AUTHORITY", "CMN_HOLIDAY", "CMN_SCHEDULE",
            "CMN_DEPT", "CMN_JBPS", "CMN_ACCESS_HIST", "CMN_PAGE_ACCESS_HIST",
            "CMN_PRVC_ACCESS_HIST", "CMN_USER_WORK_HIST", "CMN_ADMIN_WORK_HIST",
            "CMN_WORK_AUTHORITY", "CMN_USE_APLY_HIST", "CMN_AUTH_CHG_HIST",
            "CMN_ADMINIST_CODE", "CMN_BANNER", "CMN_INQUIRY",
            "CMN_CODE", "CMN_CODE_DETAIL", "CMN_BBS", "CMN_BBS_FILE",
            "CMN_STPLAT", "CMN_STPLAT_AGRE", "CMN_NTCN" })
    void everyColumnHasKoreanComment(String tableName) {
        List<Map<String, Object>> columns = jdbcTemplate.queryForList(
                "SELECT column_name, remarks FROM information_schema.columns "
                        + "WHERE table_name = ? ORDER BY ordinal_position",
                tableName);

        assertThat(columns).as("%s 의 컬럼", tableName).isNotEmpty();

        for (Map<String, Object> column : columns) {
            String columnName = String.valueOf(column.get("COLUMN_NAME"));
            Object remarks = column.get("REMARKS");

            assertThat(remarks)
                    .as("%s.%s 에 코멘트가 없다", tableName, columnName)
                    .isNotNull();
            assertThat(String.valueOf(remarks))
                    .as("%s.%s 코멘트에 한글이 없거나 깨졌다", tableName, columnName)
                    .matches(".*[가-힣].*");
        }
    }
}

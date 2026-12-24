package com.ldh.backend.cmn.menu.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.menu.dto.MenuRequest;
import com.ldh.backend.cmn.menu.dto.MenuResponse;
import com.ldh.backend.cmn.program.dto.ProgramRequest;
import com.ldh.backend.cmn.program.dto.ProgramResponse;
import com.ldh.backend.cmn.login.dto.SignupRequest;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserAuthorityRequest;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.authority.service.EgovAuthorityService;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.login.dao.EmailAuthDAO;
import com.ldh.backend.cmn.login.util.EmailAuthPurpose;
import com.ldh.backend.cmn.login.service.EgovLoginService;
import com.ldh.backend.cmn.program.service.EgovProgramService;
import com.ldh.backend.cmn.user.service.EgovUserService;

/** 메뉴·프로그램·권한 관리 비즈니스 로직 검증. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovMenuServiceTest {

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private EgovMenuService menuService;

    @Autowired
    private EgovProgramService programService;

    @Autowired
    private EgovAuthorityService authorityService;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private EgovLoginService loginService;

    @Autowired
    private EmailAuthDAO emailAuthDAO;

    /**
     * 이메일 인증까지 마치고 가입시킨다.
     * 인증코드는 개발용 구현이 로그로만 내보내므로 DB 에서 바로 읽어 쓴다.
     */
    private UserResponse signup(String loginId, String userNm) {
        String email = loginId + "@example.com";
        loginService.sendEmailCode(email, EmailAuthPurpose.SIGNUP);
        String code = emailAuthDAO.selectLatestByEmail(email, EmailAuthPurpose.SIGNUP).orElseThrow().getVrfcCd();
        loginService.verifyEmailCode(email, code, EmailAuthPurpose.SIGNUP);
        UserResponse user = loginService.insertUser(new SignupRequest(loginId, userNm, "Passw0rd!", "Passw0rd!",
                email, "010-1234-5678", "", "06236", "서울 강남구 테헤란로 1", "101호", List.of(1L), null, "공통 업무", "USER", null), "127.0.0.1");
        // 관리자가 승인한 뒤의 계정으로 만들어 준다
        userDAO.updateApproved(user.userId(), "USER");
        return user;
    }

    @Test
    void 기본_메뉴가_트리로_조립된다() {
        List<MenuResponse> tree = menuService.selectMenuTree();

        assertThat(tree).extracting(MenuResponse::menuNm).contains("시스템관리");
        MenuResponse system = tree.stream()
                .filter(m -> "시스템관리".equals(m.menuNm()))
                .findFirst()
                .orElseThrow();
        assertThat(system.children()).extracting(MenuResponse::menuNm)
                .containsExactly("메뉴관리", "공휴일관리", "부서관리", "접속이력조회",
                        "직위관리", "사용자계정관리", "사용자활동이력", "업무권한관리", "접근권한이력조회",
                        "행정코드관리", "배너관리", "문의관리", "공통코드관리", "약관관리", "접속통계");
        assertThat(system.children().get(0).programUrl()).isEqualTo("/system/menu");
    }

    @Test
    void 메뉴를_등록하고_수정하고_지운다() {
        MenuResponse created = menuService.insertMenu(
                new MenuRequest(null, null, "업무관리", 10, "업무 메뉴", "Y"));
        assertThat(created.menuId()).isNotNull();
        assertThat(created.menuOrdr()).isEqualTo(10);

        MenuResponse updated = menuService.updateMenu(created.menuId(),
                new MenuRequest(null, null, "업무관리(수정)", 20, null, "N"));
        assertThat(updated.menuNm()).isEqualTo("업무관리(수정)");
        assertThat(updated.useYn()).isEqualTo("N");

        menuService.deleteMenu(created.menuId());
        assertThatThrownBy(() -> menuService.selectMenu(created.menuId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 하위메뉴가_있으면_삭제되지_않는다() {
        MenuResponse parent = menuService.insertMenu(
                new MenuRequest(null, null, "상위", 1, null, "Y"));
        menuService.insertMenu(new MenuRequest(parent.menuId(), null, "하위", 1, null, "Y"));

        assertThatThrownBy(() -> menuService.deleteMenu(parent.menuId()))
                .isInstanceOf(DuplicateException.class)
                .hasMessageContaining("하위 메뉴");
    }

    @Test
    void 자기_하위메뉴를_상위로_지정할_수_없다() {
        MenuResponse parent = menuService.insertMenu(
                new MenuRequest(null, null, "부모", 1, null, "Y"));
        MenuResponse child = menuService.insertMenu(
                new MenuRequest(parent.menuId(), null, "자식", 1, null, "Y"));

        assertThatThrownBy(() -> menuService.updateMenu(parent.menuId(),
                new MenuRequest(child.menuId(), null, "부모", 1, null, "Y")))
                .isInstanceOf(DuplicateException.class);

        assertThatThrownBy(() -> menuService.updateMenu(parent.menuId(),
                new MenuRequest(parent.menuId(), null, "부모", 1, null, "Y")))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void 프로그램_URL_은_중복될_수_없다() {
        programService.insertProgram(new ProgramRequest("게시판", "/sample", null, "Y"));

        assertThatThrownBy(() -> programService.insertProgram(
                new ProgramRequest("게시판 복사본", "/sample", null, "Y")))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void 메뉴가_쓰는_프로그램은_삭제되지_않는다() {
        ProgramResponse program = programService.insertProgram(
                new ProgramRequest("공지사항", "/sample", null, "Y"));
        menuService.insertMenu(new MenuRequest(null, program.programId(), "공지사항", 1, null, "Y"));

        assertThatThrownBy(() -> programService.deleteProgram(program.programId()))
                .isInstanceOf(DuplicateException.class)
                .hasMessageContaining("메뉴");
    }

    @Test
    void 권한에_메뉴를_매핑하면_그_권한의_메뉴만_보인다() {
        UserResponse user = signup("menutester", "메뉴테스터");
        assertThat(user.authCd()).isEqualTo("USER");

        // 기본 매핑으로는 공지사항·일정관리·지도·자유게시판·문의하기만 보인다 (schema.sql 이 USER 권한에 걸어 둔다).
        assertThat(menuService.selectMyMenuTree(user.userId()))
                .extracting(MenuResponse::menuNm)
                .containsExactly("공지사항", "일정관리", "지도", "자유게시판", "문의하기");

        MenuResponse menu = menuService.insertMenu(
                new MenuRequest(null, null, "일반업무", 1, null, "Y"));
        authorityService.updateMenuIds("USER", List.of(menu.menuId()));

        assertThat(menuService.selectMyMenuTree(user.userId()))
                .extracting(MenuResponse::menuNm)
                .containsExactly("일반업무");

        // 매핑을 비우면 다시 안 보인다.
        authorityService.updateMenuIds("USER", List.of());
        assertThat(menuService.selectMyMenuTree(user.userId())).isEmpty();
    }

    @Test
    void 미사용_메뉴는_사이드바에_내려가지_않는다() {
        UserResponse user = signup("hiddenmenu", "숨김테스터");
        MenuResponse hidden = menuService.insertMenu(
                new MenuRequest(null, null, "숨긴메뉴", 1, null, "N"));
        authorityService.updateMenuIds("USER", List.of(hidden.menuId()));

        assertThat(menuService.selectMyMenuTree(user.userId())).isEmpty();
        // 관리 화면에서는 미사용 메뉴도 보인다.
        assertThat(menuService.selectMenuTree())
                .extracting(MenuResponse::menuNm)
                .contains("숨긴메뉴");
    }

    @Test
    void 사용자에게_권한을_부여한다() {
        UserResponse user = signup("grantme", "권한테스터");
        assertThat(userService.isAdmin(user.userId())).isFalse();

        UserResponse granted = userService.updateUserAuthority(signup("granter", "부여자").userId(), user.userId(),
                new UserAuthorityRequest("ADMIN", "담당자 변경"), "127.0.0.1");

        assertThat(granted.authCd()).isEqualTo("ADMIN");
        assertThat(userService.isAdmin(user.userId())).isTrue();
    }

    @Test
    void 없는_권한은_부여할_수_없다() {
        UserResponse user = signup("badauth", "없는권한");

        assertThatThrownBy(() -> userService.updateUserAuthority(user.userId(), user.userId(),
                new UserAuthorityRequest("NOPE", "없는 권한"), "127.0.0.1"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 기본_권한_두_건이_등록되어_있다() {
        assertThat(authorityService.selectAuthorityList())
                .extracting(a -> a.authCd())
                .contains("ADMIN", "USER");
    }
}

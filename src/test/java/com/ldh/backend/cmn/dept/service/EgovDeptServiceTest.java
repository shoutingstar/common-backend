package com.ldh.backend.cmn.dept.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.dto.DeptResponse;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.dto.UserResponse;
import com.ldh.backend.cmn.user.service.EgovUserService;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 부서관리 업무 규칙을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovDeptServiceTest {

    @Autowired
    private EgovDeptService deptService;

    @Autowired
    private EgovUserService userService;

    @Autowired
    private UserDAO userDAO;

    private DeptRequest request(String cd, String nm, Integer ordr) {
        return new DeptRequest(cd, nm, nm + " 설명", ordr, "Y");
    }

    /** 부서 확인용 사용자를 하나 만든다. 가입 흐름을 타지 않고 바로 넣는다. */
    private Long insertUser(String loginId) {
        UserVO user = new UserVO();
        user.setLoginId(loginId);
        user.setUserNm("부서테스터");
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        user.setEmail(loginId + "@example.com");
        user.setAuthCd("USER");
        user.setEmailVrfcYn("Y");
        userDAO.insert(user);
        return user.getUserId();
    }

    @Test
    void insertThenSelect() {
        DeptResponse created = deptService.insertDept(request("DEV", "개발팀", 1));

        assertThat(created.deptId()).isNotNull();
        assertThat(created.deptCd()).isEqualTo("DEV");
        assertThat(created.deptNm()).isEqualTo("개발팀");
        assertThat(created.useYn()).isEqualTo("Y");
        assertThat(created.userCnt()).isZero();

        assertThat(deptService.selectDept(created.deptId()).deptNm()).isEqualTo("개발팀");
    }

    @Test
    void rejectsDuplicatedDeptCd() {
        deptService.insertDept(request("SALES", "영업팀", 1));

        assertThatThrownBy(() -> deptService.insertDept(request("SALES", "영업2팀", 2)))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void updateKeepingOwnDeptCd() {
        DeptResponse created = deptService.insertDept(request("HR", "인사팀", 1));

        // 자기 코드를 그대로 두고 이름만 고치는 것은 중복이 아니다
        DeptResponse updated = deptService.updateDept(created.deptId(), request("HR", "인사지원팀", 5));

        assertThat(updated.deptNm()).isEqualTo("인사지원팀");
        assertThat(updated.deptOrdr()).isEqualTo(5);
    }

    @Test
    void rejectsUpdateToAnotherDeptCd() {
        deptService.insertDept(request("FIN", "재무팀", 1));
        DeptResponse other = deptService.insertDept(request("MKT", "마케팅팀", 2));

        assertThatThrownBy(() -> deptService.updateDept(other.deptId(), request("FIN", "마케팅팀", 2)))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void notFoundForUnknownDept() {
        assertThatThrownBy(() -> deptService.selectDept(999_999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteEmptyDept() {
        DeptResponse created = deptService.insertDept(request("TEMP", "임시팀", 9));

        deptService.deleteDept(created.deptId());

        assertThatThrownBy(() -> deptService.selectDept(created.deptId()))
                .isInstanceOf(NotFoundException.class);
    }

    /** 소속이 남은 부서를 지우면 사용자의 부서가 말없이 사라진다. 막아야 한다. */
    @Test
    void refusesToDeleteDeptWithUsers() {
        DeptResponse dept = deptService.insertDept(request("OPS", "운영팀", 1));
        Long userId = insertUser("deptuser1");
        userService.updateUserDept(userId, dept.deptId());

        assertThatThrownBy(() -> deptService.deleteDept(dept.deptId()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("1명");

        assertThat(deptService.selectDept(dept.deptId()).userCnt()).isEqualTo(1);
    }

    @Test
    void setAndClearUserDept() {
        DeptResponse dept = deptService.insertDept(request("QA", "품질팀", 1));
        Long userId = insertUser("deptuser2");

        UserResponse assigned = userService.updateUserDept(userId, dept.deptId());
        assertThat(assigned.deptId()).isEqualTo(dept.deptId());
        assertThat(assigned.deptNm()).isEqualTo("품질팀");

        // null 을 주면 부서 미지정으로 되돌린다
        UserResponse cleared = userService.updateUserDept(userId, null);
        assertThat(cleared.deptId()).isNull();
        assertThat(cleared.deptNm()).isNull();
    }

    @Test
    void rejectsUnknownDeptForUser() {
        Long userId = insertUser("deptuser3");

        assertThatThrownBy(() -> userService.updateUserDept(userId, 999_999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listIsOrderedByOrdrThenName() {
        deptService.insertDept(request("Z1", "가나다팀", 3));
        deptService.insertDept(request("Z2", "하하팀", 1));
        deptService.insertDept(request("Z3", "다라마팀", 1));

        List<String> names = deptService.selectDeptList().stream()
                .filter(d -> d.deptCd().startsWith("Z"))
                .map(DeptResponse::deptNm)
                .toList();

        // 정렬순서 1 인 둘이 이름 차례로 먼저 오고, 3 인 것이 뒤에 온다
        assertThat(names).containsExactly("다라마팀", "하하팀", "가나다팀");
    }
}

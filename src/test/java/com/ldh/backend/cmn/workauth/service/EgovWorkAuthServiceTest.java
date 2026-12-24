package com.ldh.backend.cmn.workauth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workauth.dto.WorkAuthRequest;
import com.ldh.backend.cmn.workauth.dto.WorkAuthResponse;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 업무권한관리 업무 규칙을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovWorkAuthServiceTest {

    @Autowired
    private EgovWorkAuthService workAuthService;

    @Autowired
    private UserDAO userDAO;

    private WorkAuthRequest request(String cd, String nm, Integer ordr) {
        return new WorkAuthRequest(cd, nm, nm + " 설명", ordr, "Y");
    }

    @Test
    void insertUpdateDelete() {
        WorkAuthResponse created = workAuthService.insertWorkAuth(request("STAFF", "인사담당", 1));
        assertThat(created.workAuthNm()).isEqualTo("인사담당");
        assertThat(created.userCnt()).isZero();

        // 자기 코드를 그대로 두고 이름만 고치는 것은 중복이 아니다
        WorkAuthResponse updated = workAuthService.updateWorkAuth(created.workAuthId(), request("STAFF", "급여담당", 2));
        assertThat(updated.workAuthNm()).isEqualTo("급여담당");
        assertThat(updated.workAuthOrdr()).isEqualTo(2);

        workAuthService.deleteWorkAuth(created.workAuthId());
        assertThatThrownBy(() -> workAuthService.selectWorkAuth(created.workAuthId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rejectsDuplicatedWorkAuthCd() {
        workAuthService.insertWorkAuth(request("MGR", "회계담당", 1));
        WorkAuthResponse other = workAuthService.insertWorkAuth(request("DGM", "구매담당", 2));

        assertThatThrownBy(() -> workAuthService.insertWorkAuth(request("MGR", "회계담당2", 3)))
                .isInstanceOf(DuplicateException.class);
        assertThatThrownBy(() -> workAuthService.updateWorkAuth(other.workAuthId(), request("MGR", "구매담당", 2)))
                .isInstanceOf(DuplicateException.class);
    }

    /** 쓰는 사람이 남은 업무권한을 지우면 사용자의 업무권한이 말없이 사라진다. 막아야 한다. */
    @Test
    void refusesToDeleteWorkAuthInUse() {
        WorkAuthResponse workAuth = workAuthService.insertWorkAuth(request("GM", "총무담당", 1));
        UserVO user = new UserVO();
        user.setLoginId("workAuthuser1");
        user.setUserNm("업무권한테스터");
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        user.setEmail("workAuthuser1@example.com");
        user.setAuthCd("USER");
        user.setEmailVrfcYn("Y");
        userDAO.insert(user);
        userDAO.updateAccount(user.getUserId(), "USER", null, null, "01", workAuth.workAuthId(), null);

        assertThatThrownBy(() -> workAuthService.deleteWorkAuth(workAuth.workAuthId()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("1명");
    }

    @Test
    void listIsOrderedByOrdrThenName() {
        workAuthService.insertWorkAuth(request("Z1", "가업무권한", 3));
        workAuthService.insertWorkAuth(request("Z2", "하업무권한", 1));
        workAuthService.insertWorkAuth(request("Z3", "다업무권한", 1));

        List<String> names = workAuthService.selectWorkAuthList().stream()
                .filter(j -> j.workAuthCd().startsWith("Z"))
                .map(WorkAuthResponse::workAuthNm)
                .toList();
        assertThat(names).containsExactly("다업무권한", "하업무권한", "가업무권한");
    }
}

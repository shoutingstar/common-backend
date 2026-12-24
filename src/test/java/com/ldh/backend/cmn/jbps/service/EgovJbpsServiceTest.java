package com.ldh.backend.cmn.jbps.service;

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
import com.ldh.backend.cmn.jbps.dto.JbpsRequest;
import com.ldh.backend.cmn.jbps.dto.JbpsResponse;
import com.ldh.backend.cmn.user.dao.UserDAO;
import com.ldh.backend.cmn.user.vo.UserVO;

/** 직위관리 업무 규칙을 인메모리 H2 로 확인한다. */
@SpringBootTest
@ActiveProfiles("h2")
@Transactional
class EgovJbpsServiceTest {

    @Autowired
    private EgovJbpsService jbpsService;

    @Autowired
    private UserDAO userDAO;

    private JbpsRequest request(String cd, String nm, Integer ordr) {
        return new JbpsRequest(cd, nm, nm + " 설명", ordr, "Y");
    }

    @Test
    void insertUpdateDelete() {
        JbpsResponse created = jbpsService.insertJbps(request("STAFF", "사원", 1));
        assertThat(created.jbpsNm()).isEqualTo("사원");
        assertThat(created.userCnt()).isZero();

        // 자기 코드를 그대로 두고 이름만 고치는 것은 중복이 아니다
        JbpsResponse updated = jbpsService.updateJbps(created.jbpsId(), request("STAFF", "주임", 2));
        assertThat(updated.jbpsNm()).isEqualTo("주임");
        assertThat(updated.jbpsOrdr()).isEqualTo(2);

        jbpsService.deleteJbps(created.jbpsId());
        assertThatThrownBy(() -> jbpsService.selectJbps(created.jbpsId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rejectsDuplicatedJbpsCd() {
        jbpsService.insertJbps(request("MGR", "과장", 1));
        JbpsResponse other = jbpsService.insertJbps(request("DGM", "차장", 2));

        assertThatThrownBy(() -> jbpsService.insertJbps(request("MGR", "과장2", 3)))
                .isInstanceOf(DuplicateException.class);
        assertThatThrownBy(() -> jbpsService.updateJbps(other.jbpsId(), request("MGR", "차장", 2)))
                .isInstanceOf(DuplicateException.class);
    }

    /** 쓰는 사람이 남은 직위를 지우면 사용자의 직위가 말없이 사라진다. 막아야 한다. */
    @Test
    void refusesToDeleteJbpsInUse() {
        JbpsResponse jbps = jbpsService.insertJbps(request("GM", "부장", 1));
        UserVO user = new UserVO();
        user.setLoginId("jbpsuser1");
        user.setUserNm("직위테스터");
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        user.setEmail("jbpsuser1@example.com");
        user.setAuthCd("USER");
        user.setEmailVrfcYn("Y");
        userDAO.insert(user);
        userDAO.updateAccount(user.getUserId(), "USER", jbps.jbpsId(), null, "01", null, null);

        assertThatThrownBy(() -> jbpsService.deleteJbps(jbps.jbpsId()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("1명");
    }

    @Test
    void listIsOrderedByOrdrThenName() {
        jbpsService.insertJbps(request("Z1", "가직위", 3));
        jbpsService.insertJbps(request("Z2", "하직위", 1));
        jbpsService.insertJbps(request("Z3", "다직위", 1));

        List<String> names = jbpsService.selectJbpsList().stream()
                .filter(j -> j.jbpsCd().startsWith("Z"))
                .map(JbpsResponse::jbpsNm)
                .toList();
        assertThat(names).containsExactly("다직위", "하직위", "가직위");
    }
}

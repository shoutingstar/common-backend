package com.ldh.backend.cmn.dept.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ldh.backend.cmn.dept.dao.DeptDAO;
import com.ldh.backend.cmn.dept.dto.DeptRequest;
import com.ldh.backend.cmn.dept.dto.DeptResponse;
import com.ldh.backend.cmn.dept.service.EgovDeptService;
import com.ldh.backend.cmn.dept.vo.DeptVO;
import com.ldh.backend.cmn.exception.BadRequestException;
import com.ldh.backend.cmn.exception.DuplicateException;
import com.ldh.backend.cmn.exception.NotFoundException;
import com.ldh.backend.cmn.workhist.util.WorkHistContext;

/** 부서관리 비즈니스 로직. */
@Service("deptService")
@Transactional(readOnly = true)
public class EgovDeptServiceImpl extends EgovAbstractServiceImpl implements EgovDeptService {

    private final DeptDAO deptDAO;

    public EgovDeptServiceImpl(DeptDAO deptDAO) {
        this.deptDAO = deptDAO;
    }

    @Override
    public List<DeptResponse> selectDeptList() {
        return deptDAO.selectAll().stream().map(DeptResponse::from).toList();
    }

    @Override
    public DeptResponse selectDept(Long deptId) {
        return DeptResponse.from(getDeptOrThrow(deptId));
    }

    @Override
    @Transactional
    public DeptResponse insertDept(DeptRequest request) {
        WorkHistContext.detail(WorkHistContext.label(request.deptNm(), request.deptCd()));
        checkDeptCdNotTaken(request.deptCd(), null);

        DeptVO dept = new DeptVO();
        dept.setDeptCd(request.deptCd());
        dept.setDeptNm(request.deptNm());
        dept.setDeptDc(request.deptDc());
        dept.setDeptOrdr(request.deptOrdrOrZero());
        dept.setUseYn(request.useYnOrDefault());
        deptDAO.insert(dept);

        leaveaTrace("dept inserted: " + dept.getDeptId() + " " + dept.getDeptCd());
        return DeptResponse.from(getDeptOrThrow(dept.getDeptId()));
    }

    @Override
    @Transactional
    public DeptResponse updateDept(Long deptId, DeptRequest request) {
        DeptVO stored = getDeptOrThrow(deptId);
        WorkHistContext.detail(WorkHistContext.change(
                WorkHistContext.label(stored.getDeptNm(), stored.getDeptCd()),
                WorkHistContext.label(request.deptNm(), request.deptCd())));
        checkDeptCdNotTaken(request.deptCd(), deptId);

        DeptVO dept = new DeptVO();
        dept.setDeptId(deptId);
        dept.setDeptCd(request.deptCd());
        dept.setDeptNm(request.deptNm());
        dept.setDeptDc(request.deptDc());
        dept.setDeptOrdr(request.deptOrdrOrZero());
        dept.setUseYn(request.useYnOrDefault());
        deptDAO.update(dept);

        leaveaTrace("dept updated: " + deptId);
        return DeptResponse.from(getDeptOrThrow(deptId));
    }

    @Override
    @Transactional
    public void deleteDept(Long deptId) {
        DeptVO stored = getDeptOrThrow(deptId);
        WorkHistContext.detail(WorkHistContext.label(stored.getDeptNm(), stored.getDeptCd()));

        // 소속이 남아 있는 부서를 지우면 사용자의 부서가 말없이 사라진다.
        // 사용자를 먼저 다른 부서로 옮기게 하고, 쓰지 않는 부서는 사용여부를 N 으로 두게 한다.
        int userCnt = deptDAO.countUsers(deptId);
        if (userCnt > 0) {
            throw new BadRequestException(
                    "이 부서에 속한 사용자가 " + userCnt + "명 있습니다. 먼저 사용자의 부서를 옮겨 주세요.");
        }

        deptDAO.delete(deptId);
        leaveaTrace("dept deleted: " + deptId);
    }

    private DeptVO getDeptOrThrow(Long deptId) {
        return deptDAO.selectById(deptId)
                .orElseThrow(() -> new NotFoundException("부서를 찾을 수 없습니다."));
    }

    /** 부서코드는 한 번만 쓸 수 있다. 수정일 때는 자기 자신을 빼고 센다. */
    private void checkDeptCdNotTaken(String deptCd, Long exceptDeptId) {
        if (deptDAO.countByDeptCd(deptCd, exceptDeptId) > 0) {
            throw new DuplicateException("이미 쓰고 있는 부서코드입니다.");
        }
    }
}

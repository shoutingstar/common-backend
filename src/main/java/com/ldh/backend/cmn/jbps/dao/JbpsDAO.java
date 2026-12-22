package com.ldh.backend.cmn.jbps.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ldh.backend.cmn.jbps.vo.JbpsVO;

/** cmn_jbps 테이블 접근. */
@Mapper
public interface JbpsDAO {

    /** 정렬순서·이름 차례로 전체 조회. 사용 인원수도 함께 센다. */
    List<JbpsVO> selectAll();

    Optional<JbpsVO> selectById(@Param("jbpsId") Long jbpsId);

    /** 직위코드 중복 확인. 수정일 때는 자기 자신을 빼고 센다. */
    int countByJbpsCd(@Param("jbpsCd") String jbpsCd, @Param("exceptJbpsId") Long exceptJbpsId);

    /** 이 직위를 쓰는 사용자 수. 0 이어야 지울 수 있다. */
    int countUsers(@Param("jbpsId") Long jbpsId);

    void insert(JbpsVO jbps);

    int update(JbpsVO jbps);

    int delete(@Param("jbpsId") Long jbpsId);
}

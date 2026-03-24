package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUserAccountInfo;
import com.vmp.ums.utils.user.ImpUserAccountInfoDTO;
import com.vmp.ums.utils.user.ImpUserSignInRecordDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImpActivityUserAccountInfoMapper {
    void add(ImpActivityUserAccountInfo userAccountInfo);
    void update(ImpActivityUserAccountInfo userAccountInfo);
    List<ImpActivityUserAccountInfo> getAccountInfoList(
            @Param("type") Integer type,
            @Param("accountId") Integer accountId,
            @Param("year") Integer year,
            @Param("month") Integer month);
    List<ImpUserAccountInfoDTO> getScrollingTextByImpId(long impId);
    List<ImpUserSignInRecordDTO> getUserSignInList(
            @Param("impId") Integer impId,
            @Param("phone") String phone,
            @Param("agentCode") String agentCode,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("accountId") Integer accountId,
            @Param("agentOrgNames") List<String> agentOrgNames);
}

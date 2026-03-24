package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUserAccount;
import com.vmp.ums.utils.user.ImpUserAccountDTO;
import com.vmp.ums.utils.user.ImpUserSignInRecordDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.sql.Timestamp;
import java.util.List;

@Mapper
public interface ImpActivityUserAccountMapper {
    void add(ImpActivityUserAccount userAccount);
    ImpActivityUserAccount findOneByUid(long uid);
    void updateQty(long id,long qty,long total);//type 1 本人打卡 2 好友助力 3 扣减
    List<ImpUserAccountDTO> getUserTotalByType(long uid);//用户活力值查询,按类型区分
    boolean userSignStatusByTimestamp(long uid, Timestamp timestamp);
    List<ImpUserSignInRecordDTO> getUserAccountList(
            @Param("impId") Integer impId,
            @Param("phone") String phone,
            @Param("agentCode") String agentCode,
            @Param("agentOrgNames") List<String> agentOrgNames,
            @Param("type") Integer type);
}

package com.vmp.ums.service;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.pojo.ImpActivityUser;
import com.vmp.ums.utils.user.ImpUserInfoUpdateDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import com.vmp.ums.utils.vo.InvitationUserInfoForOrderVo;
import org.apache.ibatis.annotations.Param;

import java.sql.Timestamp;
import java.util.List;

public interface ImpActivityUserService {
    void add(ImpActivityUser user);//活动用户表
    ImpActivityUser findOneById(long impId,long userId);
    ImpActivityUser findById(long id);
    ImpActivityUser findOneByOpenid(long impId,String openid);
    void userAccountInfoAdd(long uid, ImpUserSignInDataBO accountInfo) throws Exception;//账户流水
    void impActivityUserAdd(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception;
    JSONObject getUserRunConfigurationByUid(long uid);
    Boolean checkUserSignInStatusByTimestamp(long uid, Timestamp timestamp);
    JSONObject checkUserActivityStatusByUid(long uid);
    JSONObject getInvitationCodeInfoByUid(long uid);
    Boolean checkInviteCodeStatus(String code,long uid,int num);
    void addInviteCodeNumRecord(String code,long uid);
    JSONObject getUserSignInList(@Param("impId") Integer impId,
                                 @Param("phone") String phone,
                                 @Param("agentCode") String agentCode,
                                 @Param("startTime") String startTime,
                                 @Param("endTime") String endTime,
                                 @Param("accountId") Integer accountId,
                                 @Param("agentOrgNames") List<String> agentOrgNames,
                                 @Param("export") Boolean export,
                                 @Param("pageIndex") Integer pageIndex,
                                 @Param("pageSize") Integer pageSize);
    JSONObject getUserAccountList(@Param("impId") Integer impId,
                                  @Param("phone") String phone,
                                  @Param("agentCode") String agentCode,
                                  @Param("agentOrgNames") List<String> agentOrgNames,
                                  @Param("type") Integer type,
                                  @Param("export") Boolean export,
                                  @Param("pageIndex") Integer pageIndex,
                                  @Param("pageSize") Integer pageSize);
    JSONObject getImpSignInInfoById(@Param("impId") Integer impId);//健步走活动打卡配置查询，查团长分享限制
    Integer getImpTeamMemberNumByLeaderId(@Param("impId") Integer impId,@Param("leaderId") Integer leaderId);//团长已邀团员数查询
    Integer getImpTeamLeaderNumByAgentId(@Param("impId") Integer impId,@Param("agentId") Integer agentId);//代理人已邀团长数查询
    JSONObject saveInvitationUserInfo(long invitationUserId,InvitationUserInfoForOrderVo info);
}

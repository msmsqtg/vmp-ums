package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUserParentInfo;
import com.vmp.ums.utils.user.ImpUserAccountDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ImpActivityUserParentInfoMapper {
    void add(ImpActivityUserParentInfo parentInfo);
    List<ImpUserAccountDTO>  getAgentTotalInfo(long impId);//团队榜
    List<ImpUserAccountDTO>  getOrgTotalInfo(long impId);//机构榜
    List<ImpUserAccountDTO>  getLeaderTotalInfo(long impId,String openId);//团长榜
    ImpUserAccountDTO getAgentTotalByAid(long impId,String openId);//代理人活力值统计
    ImpActivityUserParentInfo findOneByUid(long uid);
    ImpUserAccountDTO getAgentOrgTotalByAid(long impId,String agentOrg);//代理人机构活力值统计
    List<ImpUserAccountDTO>  getLeaderPendingMemberTotalInfo(long impId,long leaderId);//团长未打卡团员查询
}

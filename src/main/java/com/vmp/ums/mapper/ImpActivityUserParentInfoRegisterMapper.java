package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUserParentInfoRegister;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityUserParentInfoRegisterMapper {
    void add(ImpActivityUserParentInfoRegister parentInfoRegister);
    Integer ImpTeamMemberNumByLeaderId(long impId,long leaderId);
    Integer ImpTeamLeaderNumByAgentId(long impId,long agentId);
}

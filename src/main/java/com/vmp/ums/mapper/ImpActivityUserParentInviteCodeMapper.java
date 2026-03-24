package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUserParentInviteCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityUserParentInviteCodeMapper {
    ImpActivityUserParentInviteCode findOneByCode(String code,long impId);
    void updateNum(ImpActivityUserParentInviteCode inviteCode);
    void add(ImpActivityUserParentInviteCode inviteCode);
}

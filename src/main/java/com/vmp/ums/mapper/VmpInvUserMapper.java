package com.vmp.ums.mapper;

import com.vmp.ums.pojo.VmpInvUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VmpInvUserMapper {
    VmpInvUser findByInvitationUserId(Long invitationUserId);
    void add(VmpInvUser vmpInvUser);
    void update(VmpInvUser vmpInvUser);
}
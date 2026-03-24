package com.vmp.ums.service;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.pojo.ImpUser;
import com.vmp.ums.utils.user.ImpUserInfoUpdateDTO;
import com.vmp.ums.utils.user.ImpUserLoginDTO;
import com.vmp.ums.utils.user.ImpUserOpenidLoginDTO;
import com.vmp.ums.utils.user.ImpUserXboxLoginDTO;

public interface ImpUserService {
    void add(ImpUser user);//用户总是通过活动注册，但是同一个用户可能参与多个活动
    void update(ImpUser user);
    ImpUser findOneByThirdInfo(int sourceType,String sourceOpenid);
    ImpUser findOneById(long id);
    JSONObject createUser(ImpUserLoginDTO impUser);
    JSONObject openidLogin(ImpUserOpenidLoginDTO impUser);
    void updateInfo(long aUid,String openid,ImpUserInfoUpdateDTO impUser) throws Exception;
    JSONObject impUserXboxLogin(ImpUserXboxLoginDTO xboxUser) throws Exception;
    JSONObject getInvitationConfig(Long invitationId,long userId);
}

package com.vmp.ums.service;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.utils.user.ImpUserInfoUpdateDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import org.apache.ibatis.annotations.Param;

public interface ImpUserBusinessService {
    void impActivityUserAdd(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception;
    void userAccountInfoAdd(long uid, ImpUserSignInDataBO accountInfo) throws Exception;//账户流水
    JSONObject userAccountLogList(long uid,
                                  @Param("type") Integer type,
                                  @Param("year") Integer year,
                                  @Param("month") Integer month,
                                  @Param("pageIndex") Integer pageIndex,
                                  @Param("pageSize") Integer pageSize);
    JSONObject impActivityPendingMemberList(
            long impId,
            long leaderId,
            @Param("pageIndex") Integer pageIndex,
            @Param("pageSize") Integer pageSize
    );
}

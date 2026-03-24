package com.vmp.ums.service;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.utils.user.ImpUserLoginDTO;

public interface ImpUserRegisterService {
    JSONObject createUser(ImpUserLoginDTO impUser);
}

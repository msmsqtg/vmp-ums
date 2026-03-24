package com.vmp.ums.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.service.ImpUserRegisterService;
import com.vmp.ums.service.ImpUserService;
import com.vmp.ums.utils.user.ImpUserLoginDTO;
import org.springframework.stereotype.Service;

@Service
public class ImpUserRegisterServiceImpl implements ImpUserRegisterService {

    private final ImpUserService impUserService;

    public ImpUserRegisterServiceImpl(ImpUserService impUserService) {
        this.impUserService = impUserService;
    }

    @Override
    public JSONObject createUser(ImpUserLoginDTO impUser) {
        return impUserService.createUser(impUser);
    }
}

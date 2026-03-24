package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpUserMapper {
    void add(ImpUser user);//用户总是通过活动注册，但是同一个用户可能参与多个活动
    void update(ImpUser user);
    ImpUser findOneByThirdInfo(int sourceType,String sourceOpenid);
    ImpUser findOneById(long id);
    ImpUser findOneByPhone(String phone);
}

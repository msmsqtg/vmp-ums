package com.vmp.ums.mapper;

import com.vmp.ums.pojo.ImpActivityUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityUserMapper {
    void add(ImpActivityUser user);//活动用户表
    void update(ImpActivityUser user);
    ImpActivityUser findOneById(long impId,long userId);
    ImpActivityUser findById(long id);
    ImpActivityUser findOneByOpenid(long impId,String openid);
    ImpActivityUser findByOpenid(String openid);
    ImpActivityUser findOneByImpIdAndPhone(long impId,String phone);
}

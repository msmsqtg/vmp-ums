package com.vmp.ums.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.vmp.ums.mapper.ImpActivityUserAccountInfoMapper;
import com.vmp.ums.mapper.ImpActivityUserAccountMapper;
import com.vmp.ums.mapper.ImpActivityUserParentInfoMapper;
import com.vmp.ums.mapper.ImpUserMapper;
import com.vmp.ums.pojo.ImpActivityUser;
import com.vmp.ums.pojo.ImpActivityUserAccount;
import com.vmp.ums.pojo.ImpActivityUserAccountInfo;
import com.vmp.ums.pojo.ImpUser;
import com.vmp.ums.service.ImpActivityUserService;
import com.vmp.ums.service.ImpUserBusinessService;
import com.vmp.ums.utils.JsonUtils;
import com.vmp.ums.utils.PageUtils;
import com.vmp.ums.utils.StringUtils;
import com.vmp.ums.utils.TimeTool;
import com.vmp.ums.utils.user.ImpUserAccountDTO;
import com.vmp.ums.utils.user.ImpUserInfoUpdateDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.sql.Timestamp;

/**
 * 用户业务逻辑
 * 负责用户附加信息的维护
 * 把外部数据存储到用户服务
 * @author xiejn
 * @version 1.0.0
 * @since 3.11.7 (引入该接口的JDK版本或项目版本)
 * @see ImpActivityUserService
 */
@Service
public class ImpUserBusinessServiceImpl implements ImpUserBusinessService {

    private final ImpActivityUserAccountMapper accountMapper;
    private final ImpActivityUserAccountInfoMapper accountInfoMapper;
    private final ImpUserMapper userMapper;
    private final ImpActivityUserService userService;
    private final ImpActivityUserParentInfoMapper parentInfoMapper;

    public ImpUserBusinessServiceImpl(ImpActivityUserAccountMapper accountMapper, ImpActivityUserAccountInfoMapper accountInfoMapper, ImpUserMapper userMapper, ImpActivityUserService userService, ImpActivityUserParentInfoMapper parentInfoMapper) {
        this.accountMapper = accountMapper;
        this.accountInfoMapper = accountInfoMapper;
        this.userMapper = userMapper;
        this.userService = userService;
        this.parentInfoMapper = parentInfoMapper;
    }
    public void update(ImpUser user) {
        userMapper.update(user);
    }
    @Override
    public void impActivityUserAdd(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception {
        userService.impActivityUserAdd(aUid,openid,impUser);
    }
    @Override
    public void userAccountInfoAdd(long uid, ImpUserSignInDataBO accountInfo) throws Exception {
        userService.userAccountInfoAdd(uid,accountInfo);
    }

    @Override
    public JSONObject userAccountLogList(long uid,Integer type, Integer year, Integer month, Integer pageIndex, Integer pageSize) {
        JSONObject obj = new JSONObject();
        //通过用户id查账户id
        PageHelper.clearPage();
        ImpActivityUserAccount account = accountMapper.findOneByUid(uid);
        if(account==null||account.getId()<=0){
            throw new RuntimeException("用户账户不存在");
        }
        PageHelper.clearPage();
        PageHelper.startPage(pageIndex,pageSize);
        //月份从1开始
        List<ImpActivityUserAccountInfo> mainList = accountInfoMapper.getAccountInfoList(type,(int) account.getId(),year,month);
        PageInfo<ImpActivityUserAccountInfo> oList = new PageInfo<>(mainList);
        List<ImpActivityUserAccountInfo> rList = oList.getList();
        JSONArray ob = JsonUtils.listToJsonArray(rList);
        for(int i=0;i<ob.size();i++){
            JSONObject object = ob.getJSONObject(i);
            if(object.getTimestamp("createTime")!=null){
                String date = TimeTool.formatTimestampToStandardYMD(object.getTimestamp("createTime"));
                object.put("date",date);
                object.remove("accountId");
                object.remove("deleteTime");
                object.remove("updateTime");
                String createTime = TimeTool.timestampToString(object.getTimestamp("createTime"));
                object.put("createTime",createTime);
            }
            if(object.getInteger("type")==2&&object.getInteger("helpUserId")!=null){
                ImpActivityUser helpUserInfo = userService.findById(object.getLong("helpUserId"));
                if(helpUserInfo!=null&&helpUserInfo.getId()>0){
                    if(!StringUtils.isNullOrBlank(helpUserInfo.getPhone())){
                        //String maskPhone = StringUtils.maskPhoneNumber(helpUserInfo.getPhone());
                        object.put("helpUserPhone",helpUserInfo.getPhone());
                    }
                    if(!StringUtils.isNullOrBlank(helpUserInfo.getName())){
                        //String maskName = StringUtils.maskLastName(helpUserInfo.getName());
                        object.put("helpUserName",helpUserInfo.getName());
                    }
                }
            }
        }
        obj.put("pages",oList.getPages());
        obj.put("total",oList.getTotal());
        obj.put("pageSize",oList.getPageSize());
        obj.put("pageNum",oList.getPageNum());
        obj.put("data",ob);
        obj.put("totalQty",account.getTotal());//累计活力值
        return obj;
    }

    @Override
    public JSONObject impActivityPendingMemberList(long impId, long leaderId, Integer pageIndex, Integer pageSize) {
        PageUtils.PageResult result = PageUtils.getPageResult(pageIndex, pageSize,
        () -> parentInfoMapper.getLeaderPendingMemberTotalInfo(impId,leaderId));
        List<ImpUserAccountDTO> dataList = result.getData();
        // 获取今天的日期
        Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
        // 使用 Stream API 遍历并设置日期
        String date = TimeTool.timestampToStringDate(currentTimestamp);
        dataList.forEach(item -> item.setCreateDate(date));
        JSONObject obj = (JSONObject) JSONObject.toJSON(result);
        return obj;
    }
}

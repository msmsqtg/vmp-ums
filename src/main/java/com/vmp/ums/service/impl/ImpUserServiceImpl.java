package com.vmp.ums.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.imp.micro.service.admin.*;
import com.vmp.ums.mapper.*;
import com.vmp.ums.pojo.*;
import com.vmp.ums.service.ImpActivityUserService;
import com.vmp.ums.service.ImpUserBusinessService;
import com.vmp.ums.service.ImpUserService;
import com.vmp.ums.utils.HttpUtils;
import com.vmp.ums.utils.MD5Util;
import com.vmp.ums.utils.SnowflakeIdGenerator;
import com.vmp.ums.utils.StringUtils;
import com.vmp.ums.utils.jwt.ImpUmsJwtUtil;
import com.vmp.ums.utils.user.*;
import com.vmp.ums.utils.wx.WeiXinService;
import com.vmp.ums.mapper.ImpActivityUserMapper;
import com.vmp.ums.mapper.ImpActivityUserParentInfoMapper;
import com.vmp.ums.mapper.ImpActivityUserParentInfoRegisterMapper;
import com.vmp.ums.mapper.ImpUserMapper;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Service
public class ImpUserServiceImpl implements ImpUserService {
    @GrpcClient("vmp-bms")
    AdminGrpc.AdminBlockingStub bmsBlockingStub;
    private static Logger logger = LoggerFactory.getLogger(ImpUserServiceImpl.class);
    private final WeiXinService weiXinService;
    private final ImpUmsJwtUtil impUmsJwtUtil;
    private final ImpUserMapper userMapper;
    private final ImpActivityUserMapper impActivityUserMapper;
    private final Environment environment;
    private final ImpActivityUserParentInfoRegisterMapper impActivityUserParentInfoRegisterMapper;
    private final ImpUserBusinessService userBusinessService;
    private final ImpActivityUserService impActivityUserService;
    private final ImpActivityUserParentInfoMapper userParentInfoMapper;
    private final VmpInvUserMapper vmpInvUserMapper;

    public ImpUserServiceImpl(WeiXinService weiXinService, ImpUmsJwtUtil impUmsJwtUtil, ImpUserMapper userMapper, ImpActivityUserMapper impActivityUserMapper, Environment environment, ImpActivityUserParentInfoRegisterMapper impActivityUserParentInfoRegisterMapper, ImpUserBusinessService userBusinessService, ImpActivityUserService impActivityUserService, ImpActivityUserParentInfoMapper userParentInfoMapper, VmpInvUserMapper vmpInvUserMapper) {
        this.weiXinService = weiXinService;
        this.impUmsJwtUtil = impUmsJwtUtil;
        this.userMapper = userMapper;
        this.impActivityUserMapper = impActivityUserMapper;
        this.environment = environment;
        this.impActivityUserParentInfoRegisterMapper = impActivityUserParentInfoRegisterMapper;
        this.userBusinessService = userBusinessService;
        this.impActivityUserService = impActivityUserService;
        this.userParentInfoMapper = userParentInfoMapper;
        this.vmpInvUserMapper = vmpInvUserMapper;
    }

    @Override
    public void add(ImpUser user) {
        userMapper.add(user);
    }

    @Override
    public void update(ImpUser user) {
        userMapper.update(user);
    }

    @Override
    public ImpUser findOneByThirdInfo(int sourceType, String sourceOpenid) {
        return userMapper.findOneByThirdInfo(sourceType,sourceOpenid);
    }

    @Override
    public ImpUser findOneById(long id) {
        return userMapper.findOneById(id);
    }

//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public JSONObject createUser(ImpUserLoginDTO impUser) {
//        // 1. 获取活动基本配置
//        AddConfigurationMainReq.Builder config = getActivityConfig(impUser.getImpId());
//
//        // 2. 获取第三方平台唯一标识 (OpenID/SessionKey)
//        SourceAuthResult authResult = getSourceOpenid(impUser, config);
//
//        // 3. 处理平台全局用户 (ImpUser)
//        ImpUser platformUser = getOrCreatePlatformUser(impUser.getSourceType(), authResult.openId);
//
//        // 4. 处理活动关联用户 (ImpActivityUser)
//        ImpActivityUser activityUser = getOrCreateActivityUser(impUser, platformUser, config);
//
//        // 5. 如果是代理人登录(Type 3)，同步扩展信息
//        if (impUser.getSourceType() == 3) {
//            syncWhiteListUserInfo(impUser, activityUser.getId());
//        }
//
//        // 6. 封装返回结果
//        return buildLoginResponse(activityUser, authResult.sessionKey);
//    }
//
//    /**
//     * 获取或创建活动参与记录 (对应 imp_activity_user 表)
//     */
//    private ImpActivityUser getOrCreateActivityUser(ImpUserLoginDTO impUser, ImpUser pu, AddConfigurationMainReq.Builder config) {
//        // 1. 检查该用户是否已在当前活动中注册过
//        ImpActivityUser au = impActivityUserMapper.findOneById(impUser.getImpId(), pu.getId());
//        if (au != null) {
//            return au;
//        }
//
//        // 2. 如果是新加入用户，且活动类型是“健步走”(Type 4)
//        if (config.getType() == 4) {
//            // 校验该团/该代理人名下的分享人数是否已达上限
//            validateShareLimit(impUser);
//        }
//
//        // 3. 执行活动注册
//        ImpActivityUser newActivityUser = new ImpActivityUser();
//        // 生成活动维度的唯一标识 (使用机器ID为2的雪花算法)
//        String activityOpenid = MD5Util.md5(String.valueOf(new SnowflakeIdGenerator(2).nextId()));
//
//        newActivityUser.setUserActivityOpenid(activityOpenid);
//        newActivityUser.setImpId(impUser.getImpId());
//        newActivityUser.setUserId(pu.getId());
//
//        impActivityUserMapper.add(newActivityUser);
//
//        // 4. 如果是健步走，注册成功后维护层级关系 (谁邀请了谁)
//        if (config.getType() == 4) {
//            handleUserRelationship(impUser, newActivityUser.getId());
//        }
//
//        return newActivityUser;
//    }
//
//    /**
//     * 校验分享人数限制 (健步走专用)
//     */
//    private void validateShareLimit(ImpUserLoginDTO impUser) {
//        // 基础校验
//        if (impUser.getAgentId() <= 0) {
//            throw new IllegalArgumentException("代理人id异常");
//        }
//
//        boolean isTeamLeaderFlow = impUser.getTeamLeaderId() > 0;
//        // 获取分享限制配置 (通过你原有的方法 getShareLimitBo)
//        ShareLimitBo.Builder shareLimit = getShareLimitBo(impUser.getImpId(), isTeamLeaderFlow);
//
//        // 如果开启了限制 (switch == 2 代表开启)
//        if (shareLimit != null && shareLimit.getSwitch() == 2) {
//            int currentMemberNum;
//            String memberType;
//
//            if (isTeamLeaderFlow) {
//                // 校验团员数
//                currentMemberNum = impActivityUserService.getImpTeamMemberNumByLeaderId(
//                        (int) impUser.getImpId(), Math.toIntExact(impUser.getTeamLeaderId()));
//                memberType = "团员";
//            } else {
//                // 校验团长数 (代理人邀请的团长)
//                currentMemberNum = impActivityUserService.getImpTeamLeaderNumByAgentId(
//                        (int) impUser.getImpId(), Math.toIntExact(impUser.getAgentId()));
//                memberType = "团长";
//            }
//
//            // 判断是否超标
//            if (currentMemberNum >= shareLimit.getLimitNum()) {
//                String msg = StringUtils.isNullOrBlank(shareLimit.getLimitMsg()) ? "名额已满" : shareLimit.getLimitMsg();
//                logger.error("{}限制触发: 当前{}数 {}, 限制 {}", msg, memberType, currentMemberNum, shareLimit.getLimitNum());
//                throw new RuntimeException(msg);
//            }
//        }
//    }
//
//    /**
//     * 获取或创建平台门户用户 (对应 imp_user 表)
//     */
//    private ImpUser getOrCreatePlatformUser(int sourceType, String sourceOpenid) {
//        // 1. 先查是否已经在平台注册过
//        ImpUser iu = userMapper.findOneByThirdInfo(sourceType, sourceOpenid);
//        if (iu != null) {
//            return iu;
//        }
//
//        // 2. 未注册则走平台注册流程
//        ImpUser newUser = new ImpUser();
//        // 生成平台内部唯一标识 (使用机器ID为1的雪花算法)
//        String platformOpenid = String.valueOf(new SnowflakeIdGenerator(1).nextId());
//        platformOpenid = MD5Util.md5(platformOpenid);
//
//        newUser.setOpenid(platformOpenid);
//        newUser.setSourceType(sourceType);
//        newUser.setSourceOpenid(sourceOpenid);
//        newUser.setStatus(1); // 默认激活状态
//
//        userMapper.add(newUser);
//        return newUser;
//    }
//
//// --- 内部封装私有方法 ---
//    /**
//     * 获取活动配置信息并校验状态
//     */
//    private AddConfigurationMainReq.Builder getActivityConfig(long impId) {
//        GetConfigurationMainInfoReq.Builder mainReq = GetConfigurationMainInfoReq.newBuilder();
//        mainReq.setImpId(impId);
//
//        GetConfigurationMainInfoResp main = bmsBlockingStub.getConfigurationMainInfo(mainReq.build());
//
//        if (main == null) {
//            throw new IllegalArgumentException("活动查询异常!");
//        }
//        if (main.getCode() != 0) {
//            throw new IllegalArgumentException(main.getMsg());
//        }
//        if (main.getData() == null) {
//            throw new IllegalArgumentException("未获取到活动数据!");
//        }
//
//        return main.getData().toBuilder();
//    }
//    private SourceAuthResult getSourceOpenid(ImpUserLoginDTO impUser, AddConfigurationMainReq.Builder config) {
//        String openId;
//        String sessionKey = null;
//
//        if (impUser.getSourceType() == 1 || impUser.getSourceType() == 2) {
//            // 校验微信配置
//            if (StringUtils.isBlank(config.getKey()) || StringUtils.isBlank(config.getSecret())) {
//                throw new IllegalArgumentException("活动微信配置(Key/Secret)缺失!");
//            }
//            weiXinService.setAppid(config.getKey());
//            weiXinService.setSecret(config.getSecret());
//
//            JSONObject miniObject = weiXinService.getOpenid(impUser.getSourceType(), impUser.getCode());
//            openId = miniObject.getString("openid");
//            sessionKey = miniObject.getString("session_key");
//
//            if (openId == null) {
//                throw new IllegalArgumentException(miniObject.getString("errmsg"));
//            }
//        } else if (impUser.getSourceType() == 3) {
//            openId = verifyWhiteListAndGetCode(impUser);
//        } else {
//            throw new IllegalArgumentException("不支持的登录来源类型");
//        }
//        return new SourceAuthResult(openId, sessionKey);
//    }
//
//    private String verifyWhiteListAndGetCode(ImpUserLoginDTO impUser) {
//        InvitationUserRegisterLoginReq.Builder loginReq = InvitationUserRegisterLoginReq.newBuilder();
//        loginReq.setImpId(impUser.getImpId());
//
//        InvitationUserRegisterLoginInfo.Builder info = InvitationUserRegisterLoginInfo.newBuilder();
//        // 批量设置属性（建议使用工具类或Bean映射）
//        if (StringUtils.isNotBlank(impUser.getName())) info.setName(impUser.getName());
//        if (StringUtils.isNotBlank(impUser.getPhoneNo())) info.setPhoneNo(impUser.getPhoneNo());
//        if (StringUtils.isNotBlank(impUser.getIdCardNo())) info.setIdCardNo(impUser.getIdCardNo());
//        if (StringUtils.isNotBlank(impUser.getVerificationCode())) info.setVerificationCode(impUser.getVerificationCode());
//        if (StringUtils.isNotBlank(impUser.getNumericWord())) info.setNumericNumber(impUser.getNumericWord());
//        if (StringUtils.isNotBlank(impUser.getStringWord())) info.setStringWord(impUser.getStringWord());
//        if (StringUtils.isNotBlank(impUser.getOrganizationName())) info.setOrganizationName(impUser.getOrganizationName());
//
//        loginReq.setInfo(info.build());
//        InvitationUserRegisterLoginResp resp = bmsBlockingStub.invitationUserRegisterLogin(loginReq.build());
//
//        if (resp == null) throw new IllegalArgumentException("代理人白名单登录异常!");
//        if (resp.getCode() != 0) throw new IllegalArgumentException(resp.getMsg());
//
//        String code = resp.getData().getCode();
//        if (code == null) throw new IllegalArgumentException("代理人白名单登录异常!");
//
//        return code;
//    }
//
//    private void handleUserRelationship(ImpUserLoginDTO impUser, long activityUserId) {
//        ImpActivityUserParentInfoRegister register = new ImpActivityUserParentInfoRegister();
//        register.setImpId(impUser.getImpId());
//        register.setActivityUserId(activityUserId);
//
//        if (impUser.getTeamLeaderId() > 0 && impUser.getAgentId() > 0) {
//            // 团员加入逻辑
//            register.setActivityUserType(2);
//            ImpActivityUserParentInfo leaderInfo = userParentInfoMapper.findOneByUid(impUser.getTeamLeaderId());
//            if (leaderInfo == null || leaderInfo.getActivityUserType() != 1) {
//                throw new IllegalArgumentException("团长信息异常或团长未激活");
//            }
//            register.setInviterId(impUser.getTeamLeaderId());
//        } else if (impUser.getTeamLeaderId() == 0 && impUser.getAgentId() > 0) {
//            // 团长加入逻辑
//            register.setActivityUserType(1);
//            GetAgentInfoByIdReq agentReq = GetAgentInfoByIdReq.newBuilder()
//                    .setAgentId(impUser.getAgentId())
//                    .setAgentActivityId(impUser.getImpId())
//                    .build();
//            GetAgentInfoByIdResp agentRes = bmsBlockingStub.getAgentInfoById(agentReq);
//            if (agentRes.getCode() != 0) {
//                throw new IllegalArgumentException(agentRes.getMsg());
//            }
//            register.setInviterId(impUser.getAgentId());
//        }
//        impActivityUserParentInfoRegisterMapper.add(register);
//    }
//
//    private void syncWhiteListUserInfo(ImpUserLoginDTO impUser, long activityUserId) {
//        VmpInvUser vmpInvUser = vmpInvUserMapper.findByInvitationUserId(activityUserId);
//        if (vmpInvUser != null && vmpInvUser.getId() != 0) {
//            return; // 已存在则不覆盖
//        }
//
//        vmpInvUser = new VmpInvUser();
//        vmpInvUser.setActivityId(impUser.getImpId());
//        vmpInvUser.setInvitationUserId(activityUserId);
//        vmpInvUser.setName(impUser.getName());
//        vmpInvUser.setPhoneNo(impUser.getPhoneNo());
//        vmpInvUser.setIdCardNo(impUser.getIdCardNo());
//        vmpInvUser.setNumericWord(impUser.getNumericWord());
//        vmpInvUser.setStringWord(impUser.getStringWord());
//        vmpInvUser.setOrganizationName(impUser.getOrganizationName());
//
//        vmpInvUserMapper.add(vmpInvUser);
//    }
//
//    private JSONObject buildLoginResponse(ImpActivityUser au, String sessionKey) {
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("activityUserId", au.getId());
//        claims.put("openid", au.getUserActivityOpenid());
//
//        String token = impUmsJwtUtil.generateToken(claims);
//
//        JSONObject result = new JSONObject();
//        result.put("token", token);
//        result.put("session_key", sessionKey);
//        result.put("openid", au.getUserActivityOpenid());
//        return result;
//    }
//    private static class SourceAuthResult {
//        String openId;
//        String sessionKey;
//        SourceAuthResult(String o, String s) { this.openId = o; this.sessionKey = s; }
//    }

    @Override
    @Transactional(rollbackFor = {IOException.class, SQLException.class,Exception.class,RuntimeException.class,IllegalArgumentException.class})
    public JSONObject createUser(ImpUserLoginDTO impUser) {
        String sourceOpenid = null;
        String sessionKey = null;
        Long whitelistId = null;
        AddConfigurationMainReq.Builder b = AddConfigurationMainReq.newBuilder();
        if(impUser.getSourceType() == 1||impUser.getSourceType() == 2){
            //通过活动Id,获取小程序openid
            GetConfigurationMainInfoReq.Builder mainReq = GetConfigurationMainInfoReq.newBuilder();
            mainReq.setImpId(impUser.getImpId());
            GetConfigurationMainInfoResp main = bmsBlockingStub.getConfigurationMainInfo(mainReq.build());
            if(main == null){
                throw new IllegalArgumentException("活动异常!");
            }
            if(main.getCode()!=0){
                throw new IllegalArgumentException(main.getMsg());
            }
            //获取小程序或者公众号配置
            b = main.getData().toBuilder();
            if(StringUtils.isNullOrBlank(b.getKey())){
                throw new IllegalArgumentException("key为空!");
            }
            if(StringUtils.isNullOrBlank(b.getSecret())){
                throw new IllegalArgumentException("秘钥为空!");
            }
            String appId = b.getKey();
            String appSecret = b.getSecret();
            logger.info("小程序appId:{},appSecret:{}",appId,appSecret);
            weiXinService.setAppid(appId);
            weiXinService.setSecret(appSecret);
            JSONObject miniObject = weiXinService.getOpenid(impUser.getSourceType(),impUser.getCode());
            sourceOpenid = miniObject.getString("openid");
            sessionKey = miniObject.getString("session_key");
            if(sourceOpenid == null){
                throw new IllegalArgumentException(miniObject.getString("errmsg"));
            }
        }else if (impUser.getSourceType() == 3) {
            //代理人白名单登录,通过活动id跟用户提交的信息校验活动、查白名单信息
            InvitationUserRegisterLoginReq.Builder loginReq = InvitationUserRegisterLoginReq.newBuilder();
            loginReq.setImpId(impUser.getImpId());
            InvitationUserRegisterLoginInfo.Builder loginInfo = InvitationUserRegisterLoginInfo.newBuilder();
            if(!StringUtils.isNullOrBlank(impUser.getName())){
                loginInfo.setName(impUser.getName());
            }
            if(!StringUtils.isNullOrBlank(impUser.getPhoneNo())){
                loginInfo.setPhoneNo(impUser.getPhoneNo());
            }
            if (!StringUtils.isNullOrBlank(impUser.getIdCardNo())){
                loginInfo.setIdCardNo(impUser.getIdCardNo());
            }
            if (!StringUtils.isNullOrBlank(impUser.getVerificationCode())){
                loginInfo.setVerificationCode(impUser.getVerificationCode());
            }
            if(!StringUtils.isNullOrBlank(impUser.getNumericWord())){
                loginInfo.setNumericNumber(impUser.getNumericWord());
            }
            if(!StringUtils.isNullOrBlank(impUser.getStringWord())){
                loginInfo.setStringWord(impUser.getStringWord());
            }
            if(!StringUtils.isNullOrBlank(impUser.getOrganizationName())){
                loginInfo.setOrganizationName(impUser.getOrganizationName());
            }
            loginReq.setInfo(loginInfo.build());
            InvitationUserRegisterLoginResp.Builder loginResp = bmsBlockingStub.invitationUserRegisterLogin(loginReq.build()).toBuilder();
            if(loginResp == null){
                throw new IllegalArgumentException("代理人白名单登录异常!");
            }
            if(loginResp.getCode()!=0){
                throw new IllegalArgumentException(loginResp.getMsg());
            }
            impUser.setSourceType(3);
            sourceOpenid = loginResp.getData().getCode();
            if(sourceOpenid == null){
                throw new IllegalArgumentException("代理人白名单登录异常!");
            }
            whitelistId = loginResp.getData().getWhitelistId();
        }
        if(sourceOpenid == null){
            throw new IllegalArgumentException("用户openid获取失败!");
        }
        //获取到的json数据,查用户是否在平台和活动注册过
        ImpUser pu = new ImpUser();
        ImpUser iu = userMapper.findOneByThirdInfo(impUser.getSourceType(),sourceOpenid);
        if(iu != null){
            pu.setId(iu.getId());
            pu.setOpenid(iu.getOpenid());
        } else {
            //平台注册
            String openid = String.valueOf((new SnowflakeIdGenerator(1)).nextId());
            openid = MD5Util.md5(openid);
            pu.setOpenid(openid);
            pu.setSourceType(impUser.getSourceType());
            pu.setSourceOpenid(sourceOpenid);
            pu.setStatus(1);
            userMapper.add(pu);
        }
        //通过平台用户id，查是否在活动注册
        ImpActivityUser au = new ImpActivityUser();
        ImpActivityUser activityUser = impActivityUserMapper.findOneById(impUser.getImpId(), pu.getId());
        if(activityUser!=null){
            //获取活动用户Id
            au.setId(activityUser.getId());
            au.setUserActivityOpenid(activityUser.getUserActivityOpenid());
        } else {
            //未注册过的用户,判断互动类型,如果是健步走,且开启了团长分享限制就校验
            if (b.getType() == 4) { // Interaction type is '健步走' (Walking)
                if(impUser.getAgentId()<=0){
                    throw new IllegalArgumentException("代理人id异常");
                }
                ShareLimitBo.Builder shareLimit = null;
                int currentMemberNum = 0;
                String memberType = ""; // For error message clarity

                if (impUser.getTeamLeaderId() > 0 && impUser.getAgentId() > 0) {
                    // Flow for users with a team leader and agent
                    shareLimit = getShareLimitBo(impUser.getImpId(), true); // true indicates team leader flow
                    Integer teamLeaderId = Math.toIntExact(impUser.getTeamLeaderId());
                    currentMemberNum = impActivityUserService.getImpTeamMemberNumByLeaderId((int) impUser.getImpId(),teamLeaderId);
                    memberType = "团员";
                } else if (impUser.getTeamLeaderId() == 0 && impUser.getAgentId() > 0) {
                    // Flow for users without a team leader but with an agent (agent-invited)
                    shareLimit = getShareLimitBo(impUser.getImpId(), false); // false indicates agent flow
                    Integer agentId = Math.toIntExact(impUser.getAgentId());
                    currentMemberNum = impActivityUserService.getImpTeamLeaderNumByAgentId((int) impUser.getImpId(),agentId); // Changed to reflect agent invites
                    memberType = "团长";
                }

                // Common share limit validation logic
                if (shareLimit != null && shareLimit.getSwitch() == 2) { // 1: Close, 2: Open (Default: 1)
                    int limitNum = shareLimit.getLimitNum();
                    String limitMsg = shareLimit.getLimitMsg();
                    if (StringUtils.isNullOrBlank(limitMsg)) {
                        limitMsg = "提示语为空"; // Default message if empty
                    }
                    if (currentMemberNum >= limitNum) {
                        logger.error(limitMsg + " (当前" + memberType + "数: " + currentMemberNum + ", 限制数: " + limitNum + ")");
                        throw new RuntimeException(limitMsg);
                    }
                }
            }

            String openid = String.valueOf((new SnowflakeIdGenerator(2)).nextId());
            openid = MD5Util.md5(openid);
            au.setUserActivityOpenid(openid);
            au.setImpId(impUser.getImpId());
            au.setUserId(pu.getId());
            impActivityUserMapper.add(au);

            if (b.getType() == 4) {
                //健步走用户注册,往注册上级表插数据
                ImpActivityUserParentInfoRegister userParentInfoRegister = new ImpActivityUserParentInfoRegister();
                userParentInfoRegister.setImpId(impUser.getImpId());
                userParentInfoRegister.setActivityUserId(au.getId());
                if (impUser.getTeamLeaderId() > 0 && impUser.getAgentId() > 0) {
                    userParentInfoRegister.setActivityUserType(2);
                    //判断团长是否正常参与活动,参与活动关系表会有记录
                    ImpActivityUserParentInfo userParentInfo = userParentInfoMapper.findOneByUid(impUser.getTeamLeaderId());
                    if(userParentInfo==null||userParentInfo.getActivityUserType()!=1){
                        throw new IllegalArgumentException("团长信息异常");
                    }
                    userParentInfoRegister.setInviterId(impUser.getTeamLeaderId());
                } else if (impUser.getTeamLeaderId() == 0 && impUser.getAgentId() > 0) {
                    userParentInfoRegister.setActivityUserType(1);
                    //判断代理人是否正常
                    GetAgentInfoByIdReq.Builder agentReq = GetAgentInfoByIdReq.newBuilder();
                    agentReq.setAgentId(impUser.getAgentId());
                    agentReq.setAgentActivityId(impUser.getImpId());
                    GetAgentInfoByIdResp.Builder agentRes = bmsBlockingStub.getAgentInfoById(agentReq.build()).toBuilder();
                    if (agentRes.getCode()!=0) {
                        throw new IllegalArgumentException(agentRes.getMsg());
                    }
                    userParentInfoRegister.setInviterId(impUser.getAgentId());
                }
                impActivityUserParentInfoRegisterMapper.add(userParentInfoRegister);
            }
        }
        if(impUser.getSourceType()==3){
            //代理人登录
            VmpInvUser vmpInvUser = vmpInvUserMapper.findByInvitationUserId(au.getId());
            if(vmpInvUser==null||vmpInvUser.getId()==0){
                VmpInvUser invUser = new VmpInvUser();
                invUser.setActivityId(impUser.getImpId());
                invUser.setInvitationUserId(au.getId());
                if(!StringUtils.isNullOrBlank(impUser.getName())){
                    invUser.setName(impUser.getName());
                }
                if(!StringUtils.isNullOrBlank(impUser.getPhoneNo())){
                    invUser.setPhoneNo(impUser.getPhoneNo());
                }
                if (!StringUtils.isNullOrBlank(impUser.getIdCardNo())){
                    invUser.setIdCardNo(impUser.getIdCardNo());
                }
                if(!StringUtils.isNullOrBlank(impUser.getNumericWord())){
                    invUser.setNumericWord(impUser.getNumericWord());
                }
                if(!StringUtils.isNullOrBlank(impUser.getStringWord())){
                    invUser.setStringWord(impUser.getStringWord());
                }
                if(!StringUtils.isNullOrBlank(impUser.getOrganizationName())){
                    invUser.setOrganizationName(impUser.getOrganizationName());
                }
                invUser.setInvitationRegisterNum(0L);
                invUser.setInvitationVisitsNum(0L);
                invUser.setActivityId(impUser.getImpId());
                invUser.setWhitelistId(whitelistId);
                vmpInvUserMapper.add(invUser);
            }
        }
        //生成token
        Map<String, Object> params = new HashMap<>();
        params.put("activityUserId",au.getId());
        params.put("openid",au.getUserActivityOpenid());
        String token = impUmsJwtUtil.generateToken(params);
        JSONObject object = new JSONObject();
        object.put("token",token);
        object.put("session_key",sessionKey);
        object.put("openid",au.getUserActivityOpenid());
        return object;
    }

    // Helper method to get ShareLimitBo and validate common fields
    private ShareLimitBo.Builder getShareLimitBo(long impId, boolean isTeamLeaderFlow) {
        GetConfigurationDetailInfoReq.Builder configurationDetailReq = GetConfigurationDetailInfoReq.newBuilder();
        configurationDetailReq.setImpId(impId);

        GetConfigurationDetailInfoResp.Builder configurationDetailResp =
                bmsBlockingStub.getConfigurationDetailInfo(configurationDetailReq.build()).toBuilder();

        if (configurationDetailResp.getCode() != 0) {
            throw new IllegalArgumentException(configurationDetailResp.getMsg());
        }

        AddConfigurationDetailReq.Builder detailResData = configurationDetailResp.getDataBuilder();
        ConfigurationSignRulesBo.Builder signRules = detailResData.getSignRulesBuilder();
        ConfigurationSignRulesUpBo.Builder configurationBo = signRules.getUp().toBuilder();

        // Determine which ShareLimitBo to use based on the flow
        if (isTeamLeaderFlow) {
            return configurationBo.getShareLimitBuilder(); // For team leader share limit
        } else {
            return configurationBo.getAgentShareLimitBuilder(); // For agent share limit
        }
    }

    @Override
    public JSONObject openidLogin(ImpUserOpenidLoginDTO impUser) {
        //判断平台用户是否存在
        ImpActivityUser impActivityUser = impActivityUserMapper.findOneByOpenid(impUser.getImpId(), impUser.getOpenid());
        if(impActivityUser == null){
            throw new IllegalArgumentException("openid非法");
        }
        //生成token
        Map<String, Object> params = new HashMap<>();
        params.put("activityUserId",impActivityUser.getId());
        params.put("openid",impActivityUser.getUserActivityOpenid());
        String token = impUmsJwtUtil.generateToken(params);
        JSONObject object = new JSONObject();
        object.put("token",token);
        object.put("openid",impActivityUser.getUserActivityOpenid());
        return object;
    }

    @Override
    public void updateInfo(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception {
        userBusinessService.impActivityUserAdd(aUid,openid,impUser);
    }

    @Override
    public JSONObject impUserXboxLogin(ImpUserXboxLoginDTO xboxUser) throws Exception {
        String url =  environment.getProperty("agent-info.host")+"/imp/xbox/login";
        ImpUserXboxLoginApiDTO req= new ImpUserXboxLoginApiDTO();
        req.setAgentId(xboxUser.getAgentId());
        req.setRedirectUrl(xboxUser.getRedirectUrl());
        req.setUid(xboxUser.getOpenid());
        req.setActivityType(xboxUser.getActivityType());
        ImpActivityUser activityUser = impActivityUserMapper.findByOpenid(xboxUser.getOpenid());
        if(activityUser==null){
            throw new Exception("活动用户不存在");
        }
        ImpUser user = userMapper.findOneById(activityUser.getUserId());
        if(user==null){
            throw new Exception("平台用户不存在");
        }
        if(StringUtils.isNullOrBlank(user.getPhone())){
            throw new Exception("用户手机号不存在");
        }
        req.setPhone(user.getPhone());
        String json = JSON.toJSONString(req);
        logger.info("免登最终入参:{}",JSON.toJSONString(json));
        String response = HttpUtils.postJson(url, json);
        JSONObject obj = JSON.parseObject(response);
        logger.info("免登最终出参:{}",JSON.toJSONString(obj));
        if(!obj.getString("code").equals("00000")){
            throw new Exception(obj.getString("msg"));
        }
        JSONObject resObj = obj.getJSONObject("data");
        return resObj;
    }

    @Override
    public JSONObject getInvitationConfig(Long invitationId,long userId) {
        // 1. RPC 调用获取原始数据
        GetInvitationConfigurationInfoByImpIdReq req = GetInvitationConfigurationInfoByImpIdReq.newBuilder()
                .setImpId(invitationId)
                .build();

        GetInvitationConfigurationInfoByImpIdResp resp = bmsBlockingStub.getInvitationConfigurationInfoByImpId(req);

        if (resp.getCode() != 0) {
            throw new IllegalArgumentException(resp.getMsg());
        }

        // 2. 解析 BMS 返回的 data 字符串 (假设 BMS 返回的是包含 activity 对象的 JSON)
        JSONObject bmsData = JSON.parseObject(resp.getData());
        // 如果 BMS 包装了一层，请根据实际情况取 key，这里假设 activityInfo 是配置主体
        JSONObject a = bmsData.containsKey("activity") ? bmsData.getJSONObject("activity") : bmsData;

        if (a == null) {
            throw new IllegalArgumentException("未找到活动配置信息");
        }

        // 3. 开始全量映射 finalData
        JSONObject finalData = new JSONObject();

        // --- 基础信息 ---
        finalData.put("id", a.getLong("id"));
        finalData.put("activity_id", a.getLong("id")); // 对应 JSON 结尾的 activity_id
        finalData.put("title", a.getString("title"));
        finalData.put("start_time", a.getString("startTime"));
        finalData.put("end_time", a.getString("endTime"));
        finalData.put("status", a.getInteger("status"));
        finalData.put("current_time", System.currentTimeMillis() / 1000);
        finalData.put("activity_type", a.getInteger("activityType"));

        // --- 背景与分享设置 ---
        finalData.put("home_bg_pic", JSON.parseArray(a.getString("homeBgPic")));
        finalData.put("share_bg_url", a.getString("shareBgUrl"));
        finalData.put("share_bg_setting", JSON.parseObject(a.getString("shareBgSetting")));
        finalData.put("share_mode", a.getInteger("shareMode"));

        // --- 载体设置 (小程序等) ---
        finalData.put("carrier_type", a.getInteger("carrierType"));
        finalData.put("carrier_setting", JSON.parseObject(a.getString("carrierSetting")));

        // --- 登录设置 ---
        finalData.put("login_switch", a.getInteger("loginSwitch"));
        finalData.put("login_whitelist_switch", a.getInteger("loginWhitelistSwitch"));
        finalData.put("login_setting", JSON.parseObject(a.getString("loginSetting")));
        finalData.put("login_form", JSON.parseArray(a.getString("loginForm")));

        // --- 数据收集设置 (B端) ---
        finalData.put("data_switch", a.getInteger("dataSwitch"));
        finalData.put("data_setting", JSON.parseObject(a.getString("dataSetting")));
        finalData.put("data_form", JSON.parseArray(a.getString("dataForm")));

        // --- C端数据设置 ---
        finalData.put("c_data_switch", a.getInteger("cDataSwitch"));
        finalData.put("c_data_setting", JSON.parseObject(a.getString("cDataSetting")));
        finalData.put("c_data_form", JSON.parseArray(a.getString("cDataForm")));

        // --- 客服与白名单高级设置 ---
        finalData.put("customer_switch", a.getInteger("customerSwitch"));
        finalData.put("customer_setting", JSON.parseObject(a.getString("customerSetting")));

        // --- 邀约规则与功能开关 ---
        finalData.put("invitation_code_switch", a.getInteger("invitationCodeSwitch"));
        finalData.put("invitation_rule_switch", a.getInteger("invitationRuleSwitch"));
        finalData.put("invitation_rule_setting", JSON.parseObject(a.getString("invitationRuleSetting")));
        finalData.put("generate_invite_poster", true);
        finalData.put("invitation_register_num_switch",
                a.getInteger("invitationRegisterNumSwitch") != null ?
                        a.getInteger("invitationRegisterNumSwitch") : 2);
        finalData.put("invitation_register_num",
                a.getInteger("invitationRegisterNum") != null ?
                        a.getInteger("invitationRegisterNum") : 0);





        // --- 第三方跳转与投票/考试 ---
        finalData.put("third_url_switch", a.getInteger("thirdUrlSwitch"));
        finalData.put("third_url", a.getString("thirdUrl"));
        finalData.put("third_vote_verify", a.getInteger("thirdVoteVerify"));
        finalData.put("third_exam_verify", a.getInteger("thirdExamVerify"));

        // --- 组团与内购 ---
        finalData.put("team_up_switch", a.getInteger("teamUpSwitch"));
        finalData.put("team_purchase_switch", a.getInteger("teamPurchaseSwitch"));
        finalData.put("team_purchase_icon", a.getString("teamPurchaseIcon"));

        // --- UMS 实时计算状态 (动态字段) ---
        finalData.put("if_visit", true);
        finalData.put("if_login", false); // 此处应结合 Token 逻辑判断
        finalData.put("if_data", false);
        finalData.put("if_share", false);
        finalData.put("user_name", "");

        if(userId>0){
            VmpInvUser user = vmpInvUserMapper.findByInvitationUserId(userId);
            if(user!=null){
                finalData.put("user_name", user.getName());
            }
            if(user.getDataRest()!=null){
                finalData.put("if_data", true);
            }
            finalData.put("if_login", true);

            if (finalData.getInteger("invitation_register_num_switch") == 1 && finalData.getInteger("invitation_register_num") >= user.getInvitationRegisterNum()){
                finalData.put("generate_invite_poster", false);
            }
        }

        // 4. 组装最外层 Result
        JSONObject result = new JSONObject();
        result.put("code", "00000");
        result.put("msg", "获取成功");
        result.put("data", finalData);
        result.put("order_main_no", "");

        return result;
    }
}

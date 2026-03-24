package com.vmp.ums.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.imp.micro.service.admin.*;
import com.vmp.ums.mapper.*;
import com.vmp.ums.pojo.*;
import com.vmp.ums.service.ImpActivityUserService;
import com.vmp.ums.utils.*;
import com.vmp.ums.service.ImpUserService;
import com.vmp.ums.utils.user.ImpUserInfoUpdateDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import com.vmp.ums.utils.user.ImpUserSignInRecordDTO;
import com.vmp.ums.utils.vo.InvitationUserInfoForOrderVo;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Service
public class ImpActivityUserServiceImpl implements ImpActivityUserService {
    @GrpcClient("vmp-bms")
    AdminGrpc.AdminBlockingStub bmsBlockingStub;
    private final ImpActivityUserMapper userMapper;
    private final ImpActivityUserAccountMapper accountMapper;
    private final ImpActivityUserAccountInfoMapper accountInfoMapper;
    private final ImpActivityUserParentInfoMapper userParentInfoMapper;
    private final ImpActivityUserParentInfoRegisterMapper userParentInfoRegisterMapper;
    private final ImpActivityUserMapper impActivityUserMapper;
    private final ImpUserMapper impUserMapper;
    private final ImpActivityUserParentInviteCodeMapper codeMapper;
    private final Environment environment;
    private final VmpInvUserMapper vmpInvUserMapper;

    public ImpActivityUserServiceImpl(ImpActivityUserMapper userMapper, ImpActivityUserAccountMapper accountMapper, ImpActivityUserAccountInfoMapper accountInfoMapper, ImpActivityUserParentInfoMapper userParentInfoMapper, ImpActivityUserParentInfoRegisterMapper userParentInfoRegisterMapper, ImpActivityUserMapper impActivityUserMapper, ImpUserMapper impUserMapper, ImpActivityUserParentInviteCodeMapper codeMapper, Environment environment, VmpInvUserMapper vmpInvUserMapper) {
        this.userMapper = userMapper;
        this.accountMapper = accountMapper;
        this.accountInfoMapper = accountInfoMapper;
        this.userParentInfoMapper = userParentInfoMapper;
        this.userParentInfoRegisterMapper = userParentInfoRegisterMapper;
        this.impActivityUserMapper = impActivityUserMapper;
        this.impUserMapper = impUserMapper;
        this.codeMapper = codeMapper;
        this.environment = environment;
        this.vmpInvUserMapper = vmpInvUserMapper;
    }

    @Override
    public void add(ImpActivityUser user) {
        userMapper.add(user);
    }

    @Override
    public ImpActivityUser findOneById(long impId, long userId) {
        return userMapper.findOneById(impId,userId);
    }

    @Override
    public ImpActivityUser findById(long id) {
        return userMapper.findById(id);
    }

    @Override
    public ImpActivityUser findOneByOpenid(long impId, String openid) {
        return userMapper.findOneByOpenid(impId, openid);
    }

    @Override
    @Transactional(rollbackFor = {SQLException.class,Exception.class,IllegalArgumentException.class,RuntimeException.class})
    public void userAccountInfoAdd(long uid, ImpUserSignInDataBO accountInfo) throws Exception {
        JSONObject statusCheckRes = checkUserActivityStatusByUid(uid);
        if(!statusCheckRes.getString("code").equals("00000")){
            throw new IllegalArgumentException(statusCheckRes.getString("msg"));
        }
        ImpActivityUser activityUser = impActivityUserMapper.findById(uid);
        if(impActivityUserMapper==null){
            throw new RuntimeException("用户不存在");
        }
        if(activityUser.getImpId()<=0){
            throw new RuntimeException("用户对应活动异常");
        }
        //判断用户是否维护了打卡条件,rules
        GetConfigurationDetailInfoReq.Builder detailReq = GetConfigurationDetailInfoReq.newBuilder();
        detailReq.setImpId(activityUser.getImpId());
        PageHelper.clearPage();
        GetConfigurationDetailInfoResp.Builder detailRes = bmsBlockingStub.getConfigurationDetailInfo(detailReq.build()).toBuilder();
        if(detailRes.getCode()!=0){
            throw new IllegalArgumentException(detailRes.getMsg());
        }
        AddConfigurationDetailReq.Builder detailResData = detailRes.getDataBuilder();
        ConfigurationRuleBo rules = detailResData.getRules();
        ConfigurationRuleUpBo ruleUp = rules.getUp();

        //打卡,需要提交资料吗
        int needInfo = ruleUp.getNeedInfo();
        if(needInfo == 1){
            List<ConfigurationRuleUpFormDataBo> formData = ruleUp.getDataList();
            for(int i=0;i<formData.size();i++){
                ConfigurationRuleUpFormDataBo o = formData.get(i);
                if(o.getCheck()==1&&o.getType().equals("name")&&accountInfo.getType()==1){//助力不要校验姓名
                    if(StringUtils.isNullOrBlank(activityUser.getName())){
                        String name = o.getName();
                        throw new RuntimeException("打卡"+name+"是必填项");
                    } else {
                        Boolean nameCheckRes = NameValidator.isValidChineseName(activityUser.getName());
                        if(!nameCheckRes){
                            throw new IllegalArgumentException("请输入您的真实姓名!");
                        }
                    }
                }
            }
        }

        ImpActivityUserAccount userAccount = accountMapper.findOneByUid(uid);
        if(userAccount==null||userAccount.getId()<=0){
            throw new Exception("用户账户不存在");
        }

        ImpActivityUserAccountInfo userAccountInfo = new ImpActivityUserAccountInfo();
        userAccountInfo.setAccountId(userAccount.getId());
        userAccountInfo.setType(accountInfo.getType());//1 本人打卡
        long qty = 0,total = 0,infoQty = 0;
        if(accountInfo.getType()==1){//本人打卡，增加可用活力值，总活力值
            //判断今天是否打过卡
            Timestamp sqlTimestamp = TimeTool.getCurrentTimestampInSeconds();
            Boolean signStatus = checkUserSignInStatusByTimestamp(uid,sqlTimestamp);
            if(signStatus){
                throw new RuntimeException("您今天已经打过卡了，不可以重复打卡哦~");
            }
            qty = accountInfo.getQty();
            total = accountInfo.getQty();
            infoQty = accountInfo.getQty();//本人打卡明细表是正数
            //团员才有的助力逻辑
            ImpActivityUserParentInfo parentInfo = userParentInfoMapper.findOneByUid(uid);
            if(parentInfo!=null&&parentInfo.getId()>0&&parentInfo.getActivityUserType()==2){
                //如果是团员的话需要给团长增加一条打卡记录,找到团长的用户id
                ImpUserSignInDataBO helpRecord = new ImpUserSignInDataBO();
                helpRecord.setType(2);
                helpRecord.setHelpUserId((int) uid);//本人id就是助力id
                ImpActivityUserAccount account = accountMapper.findOneByUid(parentInfo.getInviterId());
                if(account!=null&&account.getId()>0){
                    helpRecord.setAccountId((int) account.getId());
                    helpRecord.setQty(accountInfo.getQty());
                }
                //助力记录
                userAccountInfoAdd(parentInfo.getInviterId(), helpRecord);
            }
            //团长或团员本人打卡校验最低步数
            JSONObject minStepObject = getUserRunConfigurationByUid(uid);
            if(!minStepObject.getString("code").equals("00000")){
                throw new RuntimeException(minStepObject.getString("msg"));
            }
            if(minStepObject.getInteger("data")==null){
                throw new RuntimeException("目标步数获取失败");
            } else if(qty<minStepObject.getIntValue("data")){
                throw new RuntimeException("您今天的步数未达标，还不能打卡哦~");
            }
        } else if(accountInfo.getType()==2){
            qty = accountInfo.getQty();
            total = accountInfo.getQty();
            infoQty = accountInfo.getQty();//好友助力明细表是正数
            userAccountInfo.setHelpUserId(accountInfo.getHelpUserId());//好友打卡，需记录好友用户id
        } else if(accountInfo.getType()==3){
            qty = -accountInfo.getQty();
            total = 0;
            infoQty = -accountInfo.getQty();//扣减明细表数据是负数
        }
        userAccountInfo.setQty(infoQty);//可以是负数
        accountMapper.updateQty(userAccount.getId(),qty,total);
        accountInfoMapper.add(userAccountInfo);
    }
    /**
     * 修改用户主表手机号（组团）
     * 维护活动用户手机号和姓名（拼团、定时抽奖、健步走）
     * 健步走活动用户表手机号和姓名有修改逻辑
     * * @author xiejn
     * @version 1.0
     * @since 1.0 (引入该接口的JDK版本或项目版本)
     * @see ImpUserService (相关联的类或接口)
     * @see java.util.logging.Logger (可以链接到JDK或外部库的相关类)
     */
//    @Override
//    @Transactional(rollbackFor = {SQLException.class,Exception.class,IllegalArgumentException.class,RuntimeException.class})
//    public void impActivityUserAdd(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception {
//        //活动状态校验
//        JSONObject statusCheckRes = checkUserActivityStatusByUid(aUid);
//        if(!statusCheckRes.getString("code").equals("00000")){
//            throw new IllegalArgumentException(statusCheckRes.getString("msg"));
//        }
//
//        ImpActivityUser impActivityUser = impActivityUserMapper.findById(aUid);
//        if(impActivityUser==null){
//            throw new IllegalArgumentException("活动用户不存在,无法修复");
//        }
//
//        //判断活动类型是组团还是拼团
//        GetConfigurationMainInfoReq.Builder mainReq = GetConfigurationMainInfoReq.newBuilder();
//        mainReq.setImpId(impActivityUser.getImpId());
//        GetConfigurationMainInfoResp main = bmsBlockingStub.getConfigurationMainInfo(mainReq.build());
//        if(main == null){
//            throw new IllegalArgumentException("活动异常!");
//        }
//        if(main.getCode()!=0){
//            throw new IllegalArgumentException(main.getMsg());
//        }
//        AddConfigurationMainReq.Builder b = main.getData().toBuilder();
//        int type = b.getType();
//
//        String codeStr = "";
//        int invitationCodeSwitch = 0;
//        if (type != 1){//目前组团没有关联邀约活动，所以无法查询唯一码限制
//            //唯一码限制,校验
//            JSONObject invitationInfo = getInvitationCodeInfoByUid(aUid);
//            if(!invitationInfo.getString("code").equals("00000")){
//                throw new IllegalArgumentException(invitationInfo.getString("msg"));
//            }
//            JSONObject invitationObj = invitationInfo.getJSONObject("data");
//            invitationCodeSwitch = invitationObj.getIntValue("codeSwitch");
//
//            //如果openid对应的用户没有绑过上级就校验
//            ImpActivityUserParentInfo activityUserParentInfo = userParentInfoMapper.findOneByUid(aUid);
//            boolean checkCodeStatus = true;//默认校验
//            if(activityUserParentInfo!=null&&activityUserParentInfo.getId()>0){
//                checkCodeStatus = false;
//            }
//            if(checkCodeStatus && impUser.getInviterType() == 1 && invitationCodeSwitch == 1 && StringUtils.isNullOrBlank(impUser.getInviteCode()) && !StringUtils.isNullOrBlank(impUser.getPhone())){
//                throw new RuntimeException("代理人唯一码是空值");
//            }
//            if(checkCodeStatus && impUser.getInviterType() == 1 && invitationCodeSwitch == 1 && !StringUtils.isNullOrBlank(impUser.getInviteCode()) && !StringUtils.isNullOrBlank(impUser.getPhone())){
//                //开启了唯一码限制
//                String code = impUser.getInviteCode();
//                String replacedCode = code.replace(" ", "+");
//                String key = environment.getProperty("invitation-aes.key");
//                String iv = environment.getProperty("invitation-aes.iv");
//                String codeRes = AesCryptoUtil.decryptAesCbcFixedIV(replacedCode, key, iv);
//                if(StringUtils.isNullOrBlank(codeRes)){
//                    throw new RuntimeException("唯一码异常");
//                }
//                codeStr = codeRes;
//                int invitationCodeNum = invitationObj.getIntValue("codeNum");
//                //查询唯一码使用次数,找不到或者小于等于invitationCodeNum都正常
//                Boolean checkCodeNum = checkInviteCodeStatus(codeStr,aUid,invitationCodeNum);
//                if(!checkCodeNum){
//                    String invitationCodeMsg = invitationObj.getString("codeSwitchMsg");
//                    if(!StringUtils.isNullOrBlank(invitationCodeMsg)){
//                        throw new RuntimeException(invitationCodeMsg);
//                    } else {
//                        throw new RuntimeException("唯一码提示语异常");
//                    }
//                }
//            }
//        }
//
//        if(type == 1){
//            //判断手机号是否绑定过用户
//            ImpUser user = impUserMapper.findOneByPhone(impUser.getPhone());
//            if(user!=null&&user.getPhone().equals(impUser.getPhone())&&impActivityUser.getUserId()!=user.getId()){
//                throw new IllegalArgumentException("手机号已绑定平台用户");
//            }
//            //平台用户表
//            ImpUser user1 = findOneById(impActivityUser.getUserId());
//            if(!impUser.getNickname().isEmpty()){
//                user1.setNickname(impUser.getNickname());
//            }
//            if(!impUser.getPhone().isEmpty()){
//                user1.setPhone(impUser.getPhone());
//            }
//            if(!impUser.getProfilePhoto().isEmpty()){
//                user1.setProfilePhoto(impUser.getProfilePhoto());
//            }
//            update(user1);
//        } else {//修改活动用户表,4健步走用户手机号维护已是这个逻辑
//            if(!StringUtils.isNullOrBlank(impUser.getPhone())&&(impActivityUser.getPhone()==null||!impActivityUser.getPhone().equals(impUser.getPhone()))){//修改或者新增
//                ImpActivityUser activityUser = impActivityUserMapper.findOneByImpIdAndPhone(impActivityUser.getImpId(), impUser.getPhone());
//                if(activityUser!=null){
//                    throw new IllegalArgumentException("手机号已参与过该活动");
//                }
//                impActivityUser.setPhone(impUser.getPhone());
//            }
//            if(!StringUtils.isNullOrBlank(impUser.getNickname())&&(impActivityUser.getName()==null||!impActivityUser.getName().equals(impUser.getNickname()))){
//                Boolean nameCheckRes = NameValidator.isValidChineseName(impUser.getNickname());
//                if(!nameCheckRes){
//                    throw new IllegalArgumentException("请输入您的真实姓名!");
//                }
//                impActivityUser.setName(impUser.getNickname());
//            }
//            impActivityUserMapper.update(impActivityUser);
//            if(type==4){//如果是健步走才有账户和用户关系绑定的逻辑
//                //账户新增
//                ImpActivityUserAccount userA = accountMapper.findOneByUid(impActivityUser.getId());
//                if(userA==null){//没有就新增
//                    ImpActivityUserAccount userAccount = new ImpActivityUserAccount();
//                    userAccount.setActivityUserId(aUid);
//                    userAccount.setQty(0);
//                    userAccount.setTotal(0);
//                    accountMapper.add(userAccount);
//                }
//                //上级维护
//                ImpActivityUserParentInfo userP = userParentInfoMapper.findOneByUid(impActivityUser.getId());
//                if(userP==null){
//                    ImpActivityUserParentInfo userParentInfo = new ImpActivityUserParentInfo();
//                    userParentInfo.setActivityUserId(aUid);
//                    userParentInfo.setInviterId(impUser.getInviterId());//邀请人是必填项
//                    long agentId = 0;
//                    if(impUser.getInviterType()==1){//邀请人是代理人
//                        userParentInfo.setActivityUserType(1);//团长
//                        agentId = impUser.getInviterId();
//                    } else if (impUser.getInviterType()==2){//邀请人是团长
//                        userParentInfo.setActivityUserType(2);//团员
//                        //通过上级查代理人信息
//                        ImpActivityUserParentInfo parent = userParentInfoMapper.findOneByUid(impUser.getInviterId());
//                        if(parent==null){
//                            throw new RuntimeException("邀请人查询失败");
//                        }
//                        agentId = parent.getInviterId();
//                    }
//                    //获取代理人信息
//                    GetAgentInfoByIdReq.Builder agentReq = GetAgentInfoByIdReq.newBuilder();
//                    agentReq.setAgentActivityId(impActivityUser.getImpId());
//                    agentReq.setAgentId(agentId);
//                    agentReq.setType(4);
//                    GetAgentInfoByIdResp.Builder agentRes = bmsBlockingStub.getAgentInfoById(agentReq.build()).toBuilder();
//                    if(agentRes.getCode()!=0){
//                        throw new RuntimeException(agentRes.getMsg());
//                    }
//                    AgentInfoDTO.Builder agentInfo = agentRes.getDataBuilder();
//                    if(agentInfo==null){
//                        throw new RuntimeException("代理人信息为空");
//                    }
//                    if(!StringUtils.isNullOrBlank(agentInfo.getNumericWord())){
//                        userParentInfo.setAgentCode(agentInfo.getNumericWord());
//                    }
//                    if(!StringUtils.isNullOrBlank(agentInfo.getName())){
//                        userParentInfo.setAgentName(agentInfo.getName());
//                    }
//                    if(!StringUtils.isNullOrBlank(agentInfo.getPhone())){
//                        userParentInfo.setAgentPhone(agentInfo.getPhone());
//                    }
//                    if(!StringUtils.isNullOrBlank(agentInfo.getOrganizationName())){
//                        userParentInfo.setAgentOrg(agentInfo.getOrganizationName());
//                    }
//                    if(!StringUtils.isNullOrBlank(agentInfo.getOpenid())){
//                        userParentInfo.setAgentOpenid(agentInfo.getOpenid());
//                    }
//                    userParentInfoMapper.add(userParentInfo);
//                    if(impUser.getInviterType() == 1 && invitationCodeSwitch == 1){
//                        //维护唯一码使用情况
//                        addInviteCodeNumRecord(codeStr,aUid);
//                    }
//                }
//            }
//        }
//    }

    /**
     * 修改用户主表手机号（组团）
     * 维护活动用户手机号和姓名（拼团、定时抽奖、健步走）
     * 健步走活动用户表手机号和姓名有修改逻辑
     * 修改用户主表手机号/维护活动用户信息
     * 业务涵盖：组团(type=1)、拼团(type=2)、抽奖(type=3)、健步走(type=4)
     */
    @Override
    @Transactional(rollbackFor = {SQLException.class, Exception.class, IllegalArgumentException.class, RuntimeException.class})
    public void impActivityUserAdd(long aUid, String openid, ImpUserInfoUpdateDTO impUser) throws Exception {

        // 1. 基础状态校验
        checkActivityStatus(aUid);

        ImpActivityUser impActivityUser = impActivityUserMapper.findById(aUid);
        if (impActivityUser == null) {
            throw new IllegalArgumentException("活动用户不存在, 无法修复");
        }

        // 2. 获取活动配置并识别类型
        AddConfigurationMainReq config = getActivityConfig(impActivityUser.getImpId());
        int activityType = config.getType();

        // 3. 用户信息分流更新 (核心修改逻辑)
        if (activityType == 1) {
            // 组团模式：修改平台全局用户主表 (ImpUser)
            updateGlobalPlatformUser(impActivityUser.getUserId(), impUser);
        } else {
            // 其他模式：修改活动局部用户表 (ImpActivityUser)
            updateLocalActivityUser(impActivityUser, impUser);
        }

        // 4. 特定活动业务处理 (如健步走：包含邀请码校验、账户创建、上级绑定)
        if (activityType == 4) {
            handleWalkingSpecialBusiness(aUid, impActivityUser, impUser);
        }
    }

    // ==================== 核心逻辑封装 ====================

    /**
     * 健步走专项业务逻辑
     */
    private void handleWalkingSpecialBusiness(long aUid, ImpActivityUser user, ImpUserInfoUpdateDTO dto) throws Exception {
        // A. 邀请码前置校验与解密 (仅在此处处理，解耦主流程)
        String decryptedInviteCode = validateAndDecryptInviteCode(aUid, dto);

        // B. 账户初始化 (幂等处理)
        if (accountMapper.findOneByUid(user.getId()) == null) {
            ImpActivityUserAccount newAccount = new ImpActivityUserAccount();
            newAccount.setActivityUserId(aUid);
            newAccount.setQty(0);
            newAccount.setTotal(0);
            accountMapper.add(newAccount);
        }

        // C. 上级关系绑定维护
        if (userParentInfoMapper.findOneByUid(user.getId()) == null) {
            ImpActivityUserParentInfo parentInfo = new ImpActivityUserParentInfo();
            parentInfo.setActivityUserId(aUid);
            parentInfo.setInviterId(dto.getInviterId());

            // 计算代理人 ID
            long agentId = (dto.getInviterType() == 1) ? dto.getInviterId() : getAgentIdByParent(dto.getInviterId());
            parentInfo.setActivityUserType(dto.getInviterType());

            // 填充代理人详情 (RPC 调用)
            fillAgentInfoToRecord(parentInfo, agentId, user.getImpId());

            userParentInfoMapper.add(parentInfo);

            // D. 记录唯一码使用情况 (仅限代理人邀请且校验通过时)
            if (dto.getInviterType() == 1 && !StringUtils.isNullOrBlank(decryptedInviteCode)) {
                addInviteCodeNumRecord(decryptedInviteCode, aUid);
            }
        }
    }

    /**
     * 邀请码校验逻辑 (内部解密)
     */
    private String validateAndDecryptInviteCode(long aUid, ImpUserInfoUpdateDTO impUser) throws Exception {
        JSONObject invitationInfo = getInvitationCodeInfoByUid(aUid);
        if (!"00000".equals(invitationInfo.getString("code"))) {
            throw new IllegalArgumentException(invitationInfo.getString("msg"));
        }

        JSONObject data = invitationInfo.getJSONObject("data");
        int switchOn = data.getIntValue("codeSwitch");

        // 如果用户已有上级，则跳过后续校验
        ImpActivityUserParentInfo existingParent = userParentInfoMapper.findOneByUid(aUid);
        if (existingParent != null && existingParent.getId() > 0) {
            return "";
        }

        // 代理人邀请码强制校验
        if (impUser.getInviterType() == 1 && switchOn == 1) {
            if (StringUtils.isNullOrBlank(impUser.getInviteCode())) {
                throw new RuntimeException("代理人唯一码是空值");
            }
            if (!StringUtils.isNullOrBlank(impUser.getPhone())) {
                String key = environment.getProperty("invitation-aes.key");
                String iv = environment.getProperty("invitation-aes.iv");
                String decrypted = AesCryptoUtil.decryptAesCbcFixedIV(impUser.getInviteCode().replace(" ", "+"), key, iv);

                if (StringUtils.isNullOrBlank(decrypted)) {
                    throw new RuntimeException("唯一码异常");
                }

                // 次数限制校验
                if (!checkInviteCodeStatus(decrypted, aUid, data.getIntValue("codeNum"))) {
                    String msg = data.getString("codeSwitchMsg");
                    throw new RuntimeException(!StringUtils.isNullOrBlank(msg) ? msg : "唯一码提示语异常");
                }
                return decrypted;
            }
        }
        return "";
    }

    /**
     * 更新全局平台用户 (Type=1)
     */
    private void updateGlobalPlatformUser(long userId, ImpUserInfoUpdateDTO dto) {
        ImpUser userInDb = impUserMapper.findOneByPhone(dto.getPhone());
        if (userInDb != null && userInDb.getId() != userId) {
            throw new IllegalArgumentException("手机号已绑定平台其他用户");
        }

        ImpUser platformUser = findOneById(userId);
        if (!StringUtils.isNullOrBlank(dto.getNickname())) platformUser.setNickname(dto.getNickname());
        if (!StringUtils.isNullOrBlank(dto.getPhone())) platformUser.setPhone(dto.getPhone());
        if (!StringUtils.isNullOrBlank(dto.getProfilePhoto())) platformUser.setProfilePhoto(dto.getProfilePhoto());

        update(platformUser);
    }

    /**
     * 更新活动局部用户 (Type!=1)
     */
    private void updateLocalActivityUser(ImpActivityUser activeUser, ImpUserInfoUpdateDTO dto) {
        if (!StringUtils.isNullOrBlank(dto.getPhone()) && (activeUser.getPhone() == null || !activeUser.getPhone().equals(dto.getPhone()))) {
            ImpActivityUser duplicate = impActivityUserMapper.findOneByImpIdAndPhone(activeUser.getImpId(), dto.getPhone());
            if (duplicate != null) throw new IllegalArgumentException("手机号已参与过该活动");
            activeUser.setPhone(dto.getPhone());
        }

        if (!StringUtils.isNullOrBlank(dto.getNickname()) && (activeUser.getName() == null || !activeUser.getName().equals(dto.getNickname()))) {
            if (!NameValidator.isValidChineseName(dto.getNickname())) {
                throw new IllegalArgumentException("请输入您的真实姓名!");
            }
            activeUser.setName(dto.getNickname());
        }
        impActivityUserMapper.update(activeUser);
    }

    // ==================== 私有辅助/RPC 方法 ====================

    private void checkActivityStatus(long aUid) {
        JSONObject res = checkUserActivityStatusByUid(aUid);
        if (!"00000".equals(res.getString("code"))) {
            throw new IllegalArgumentException(res.getString("msg"));
        }
    }

    private AddConfigurationMainReq getActivityConfig(long impId) {
        GetConfigurationMainInfoReq req = GetConfigurationMainInfoReq.newBuilder().setImpId(impId).build();
        GetConfigurationMainInfoResp resp = bmsBlockingStub.getConfigurationMainInfo(req);
        if (resp == null || resp.getCode() != 0) {
            throw new IllegalArgumentException(resp == null ? "活动异常!" : resp.getMsg());
        }
        return resp.getData().toBuilder().build();
    }

    private long getAgentIdByParent(long inviterId) {
        ImpActivityUserParentInfo parent = userParentInfoMapper.findOneByUid(inviterId);
        if (parent == null) throw new RuntimeException("邀请人查询失败");
        return parent.getInviterId();
    }

    private void fillAgentInfoToRecord(ImpActivityUserParentInfo record, long agentId, long impId) {
        GetAgentInfoByIdReq req = GetAgentInfoByIdReq.newBuilder()
                .setAgentActivityId(impId).setAgentId(agentId).setType(4).build();
        GetAgentInfoByIdResp res = bmsBlockingStub.getAgentInfoById(req);

        if (res.getCode() != 0 || res.getData() == null) {
            throw new RuntimeException(res == null ? "代理人信息为空" : res.getMsg());
        }

        AgentInfoDTO agent = res.getData();
        if (!StringUtils.isNullOrBlank(agent.getNumericWord())) record.setAgentCode(agent.getNumericWord());
        if (!StringUtils.isNullOrBlank(agent.getName())) record.setAgentName(agent.getName());
        if (!StringUtils.isNullOrBlank(agent.getPhone())) record.setAgentPhone(agent.getPhone());
        if (!StringUtils.isNullOrBlank(agent.getOrganizationName())) record.setAgentOrg(agent.getOrganizationName());
        if (!StringUtils.isNullOrBlank(agent.getOpenid())) record.setAgentOpenid(agent.getOpenid());
    }

    @Override
    public JSONObject getUserRunConfigurationByUid(long uid) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            //先获取用户身份
            ImpActivityUserParentInfo userParentInfo = userParentInfoMapper.findOneByUid(uid);
            if(userParentInfo==null){
                throw new Exception("用户身份信息异常");
            }
            ImpActivityUser userInfo = impActivityUserMapper.findById(uid);
            if(userParentInfo==null){
                throw new Exception("活动用户信息异常");
            }
            GetConfigurationDetailInfoReq.Builder configurationDetailReq = GetConfigurationDetailInfoReq.newBuilder();
            configurationDetailReq.setImpId(userInfo.getImpId());
            GetConfigurationDetailInfoResp.Builder configurationDetailResp =   bmsBlockingStub.getConfigurationDetailInfo(configurationDetailReq.build()).toBuilder();
            if(configurationDetailResp.getCode()!=0){
                throw new Exception(configurationDetailResp.getMsg());
            }
            AddConfigurationDetailReq.Builder detailResData = configurationDetailResp.getDataBuilder();
            ConfigurationSignRulesBo.Builder signRules = detailResData.getSignRulesBuilder();
            ConfigurationSignRulesUpBo.Builder configurationBo = ConfigurationSignRulesUpBo.newBuilder();
            if(userParentInfo.getActivityUserType()==1) {
                configurationBo = signRules.getUp().toBuilder();
            } else if (userParentInfo.getActivityUserType() == 2){
                configurationBo = signRules.getHelpBuilder();
            }
            long minStep = configurationBo.getMinStep();//目标步数
            object.put("data",minStep);
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg","活动用户信息异常");
        }
        return object;
    }

    public void update(ImpUser user) {
        impUserMapper.update(user);
    }
    public ImpUser findOneById(long id) {
        return impUserMapper.findOneById(id);
    }
    /**
     * 用户指定日期timestamp,是否打过卡,true打过 false 没有
     * * @author xiejn
     * @version 1.0
     * @since 1.0 (引入该接口的JDK版本或项目版本)
     * @see ImpUserService (相关联的类或接口)
     * @see java.util.logging.Logger (可以链接到JDK或外部库的相关类)
     */
    @Override
    public Boolean checkUserSignInStatusByTimestamp(long uid, Timestamp timestamp) {
        return accountMapper.userSignStatusByTimestamp(uid,timestamp);
    }

    @Override
    public JSONObject checkUserActivityStatusByUid(long uid) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            ImpActivityUser user = impActivityUserMapper.findById(uid);
            if(user==null){
                throw new RuntimeException("活动用户不存在");
            }
            CheckActivityStatusReq.Builder statusReq = CheckActivityStatusReq.newBuilder();
            statusReq.setImpId(user.getImpId());
            CheckActivityStatusResp.Builder statusRes = bmsBlockingStub.checkActivityStatus(statusReq.build()).toBuilder();
            if(statusRes.getCode()!=0){
                throw new RuntimeException(statusRes.getMsg());
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject getInvitationCodeInfoByUid(long uid) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            ImpActivityUser user = impActivityUserMapper.findById(uid);
            if(user==null){
                throw new RuntimeException("活动用户不存在");
            }
            GetInvitationConfigurationInfoByImpIdReq.Builder builder = GetInvitationConfigurationInfoByImpIdReq.newBuilder();
            builder.setImpId(user.getImpId());
            builder.setType(12);
            GetInvitationConfigurationInfoByImpIdResp.Builder res = bmsBlockingStub.getInvitationConfigurationInfoByImpId(builder.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            JSONObject obj = new JSONObject();
            if(!StringUtils.isNullOrBlank(res.getData())){
                JSONObject o = JSON.parseObject(res.getData());
                if(o.getInteger("invitationCodeSwitch")!=null){
                    obj.put("codeSwitch",o.getIntValue("invitationCodeSwitch"));
                }
                if(o.getInteger("invitationCodeNum")!=null){
                    obj.put("codeNum",o.getIntValue("invitationCodeNum"));
                }
                if(!StringUtils.isNullOrBlank(o.getString("invitationCodeSwitchMsg"))){
                    obj.put("codeSwitchMsg",o.getString("invitationCodeSwitchMsg"));
                }
            }
            object.put("data",obj);
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public Boolean checkInviteCodeStatus(String code,long uid, int num) {
        Boolean res = true;
        ImpActivityUser user = impActivityUserMapper.findById(uid);
        if(user==null){
            res = false;
        }
        ImpActivityUserParentInviteCode co = codeMapper.findOneByCode(code,user.getImpId());
        if(co!=null){
            if(co.getNum()>=num){
                res = false;
            }
        }
        return res;
    }

    @Override
    public void addInviteCodeNumRecord(String code, long uid) {
        ImpActivityUser user = impActivityUserMapper.findById(uid);
        if(user==null){
            throw new RuntimeException("用户异常");
        }
        long impId = user.getImpId();
        ImpActivityUserParentInviteCode co = codeMapper.findOneByCode(code,impId);
        if(co==null){
            //新增
            ImpActivityUserParentInviteCode c = new ImpActivityUserParentInviteCode();
            c.setImpId(impId);
            c.setInviteCode(code);
            c.setNum(1);
            codeMapper.add(c);
        } else {
            //修改
            co.setNum(1);
            codeMapper.updateNum(co);
        }
    }
    @Override
    public JSONObject getUserSignInList(Integer impId, String phone, String agentCode, String startTime, String endTime,Integer accountId,List<String> agentOrgNames,Boolean export, Integer pageIndex, Integer pageSize) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            if(export!=null&&export){
                List<ImpUserSignInRecordDTO> list = accountInfoMapper.getUserSignInList(impId, phone, agentCode, startTime, endTime, accountId,agentOrgNames);
                JSONArray ob = JsonUtils.listToJsonArray(list);
                object.put("data", ob);
            } else {
                PageUtils.PageResult result = PageUtils.getPageResult(pageIndex, pageSize, () -> accountInfoMapper.getUserSignInList(impId, phone, agentCode, startTime, endTime, accountId,agentOrgNames));
                JSONObject obj = (JSONObject) JSONObject.toJSON(result);
                obj.put("code","00000");
                obj.put("msg","操作成功");
                return obj;
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject getUserAccountList(Integer impId, String phone, String agentCode, List<String> agentOrgNames,Integer type, Boolean export, Integer pageIndex, Integer pageSize) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            if(export!=null&&export){
                List<ImpUserSignInRecordDTO> list = accountMapper.getUserAccountList(impId, phone, agentCode,agentOrgNames,type);
                JSONArray ob = JsonUtils.listToJsonArray(list);
                object.put("data", ob);
            } else {
                PageUtils.PageResult result = PageUtils.getPageResult(pageIndex, pageSize, () -> accountMapper.getUserAccountList(impId, phone, agentCode,agentOrgNames,type));
                // 将 PageResult 对象转换为 JSONObject
                JSONObject obj = (JSONObject) JSONObject.toJSON(result);
                obj.put("code","00000");
                obj.put("msg","操作成功");
                return obj;
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject getImpSignInInfoById(Integer impId) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            //查活动信息
            GetH5ConfigurationSignInInfoReq.Builder req = GetH5ConfigurationSignInInfoReq.newBuilder();
            req.setImpId(impId);
            GetH5ConfigurationSignInInfoResp.Builder res = bmsBlockingStub.getH5ConfigurationSignInInfo(req.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            object.put("data",res.getData());
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public Integer getImpTeamMemberNumByLeaderId(Integer impId,Integer leaderId) {
        Integer memberNum = userParentInfoRegisterMapper.ImpTeamMemberNumByLeaderId(impId,leaderId);
        return memberNum;
    }

    @Override
    public Integer getImpTeamLeaderNumByAgentId(Integer impId,Integer agentId) {
        Integer memberNum = userParentInfoRegisterMapper.ImpTeamLeaderNumByAgentId(impId,agentId);
        return memberNum;
    }

    @Override
    public JSONObject saveInvitationUserInfo(long invitationUserId,InvitationUserInfoForOrderVo info) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            VmpInvUser vmpInvOrder =  vmpInvUserMapper.findByInvitationUserId(invitationUserId);
            CheckInvitationUserInfoForOrderReq.Builder req = CheckInvitationUserInfoForOrderReq.newBuilder();
            req.setInvitationId(vmpInvOrder.getActivityId());
            req.setInvitationUserId(invitationUserId);
            InvitationUserInfoForOrderBo.Builder builder = InvitationUserInfoForOrderBo.newBuilder();
            InvitationUserInfoForOrderVo i = info;
            if(!StringUtils.isNullOrBlank(i.getName())){
                builder.setName(i.getName());
            }
            if(!StringUtils.isNullOrBlank(i.getPhone_no())){
                builder.setPhoneNo(i.getPhone_no());
            }
            if(!StringUtils.isNullOrBlank(i.getVerification_code())){
                builder.setVerificationCode(i.getVerification_code());
            }
            if(!StringUtils.isNullOrBlank(i.getId_card_no())){
                builder.setIdCardNo(i.getId_card_no());
            }
            if(!StringUtils.isNullOrBlank(i.getNumeric_word())){
                builder.setNumericWord(i.getNumeric_word());
            }
            if(!StringUtils.isNullOrBlank(i.getString_word())){
                builder.setStringWord(i.getString_word());
            }
            if(!StringUtils.isNullOrBlank(i.getOrganization_name())){
                builder.setOrganizationName(i.getString_word());
            }
            if(i.getLottery_count()!=0){
                builder.setLotteryCount(i.getLottery_count());
            }
            if(i.getGender()!=0){
                builder.setGender(i.getGender());
            }
            if (!StringUtils.isNullOrBlank(i.getRegion())){
                builder.setRegion(i.getRegion());
            }
            if(!StringUtils.isNullOrBlank(i.getImage_text())){
                builder.setImageText(i.getImage_text());
            }
            req.setData(builder.build());
            CheckInvitationUserInfoForOrderResp.Builder resp = bmsBlockingStub.checkInvitationUserInfoForOrder(req.build()).toBuilder();
            if(resp.getCode()!=0){
                throw new RuntimeException(resp.getMsg());
            }
            //保存
            com.imp.micro.service.admin.InvitationUserInfoForOrderVo.Builder res = resp.getData().toBuilder();
            vmpInvOrder.setInvitationUserId(res.getInvitationUserId());
            InvitationUserInfoForOrderVo formData = new InvitationUserInfoForOrderVo();
            if(!StringUtils.isNullOrBlank(res.getName())){
                formData.setName(res.getName());
            }
            if(!StringUtils.isNullOrBlank(res.getPhoneNo())){
                formData.setPhone_no(res.getPhoneNo());
            }
            if(!StringUtils.isNullOrBlank(res.getVerificationCode())){
                formData.setVerification_code(res.getVerificationCode());
            }
            if(!StringUtils.isNullOrBlank(res.getIdCardNo())){
                formData.setId_card_no(res.getIdCardNo());
            }
            if(!StringUtils.isNullOrBlank(res.getNumericWord())){
                formData.setNumeric_word(res.getNumericWord());
            }
            if(!StringUtils.isNullOrBlank(res.getStringWord())){
                formData.setString_word(res.getStringWord());
            }
            if(!StringUtils.isNullOrBlank(res.getOrganizationName())){
                formData.setOrganization_name(res.getOrganizationName());
            }
            if(res.getLotteryCount()!=0){
                formData.setLottery_count((int) res.getLotteryCount());
            }
            if(res.getGender()!=0){
                formData.setGender(res.getGender());
            }
            if (!StringUtils.isNullOrBlank(res.getRegion())){
                formData.setRegion(res.getRegion());
            }
            if(!StringUtils.isNullOrBlank(res.getImageText())){
                formData.setImage_text(res.getImageText());
            }
            vmpInvOrder.setDataRest(JSON.toJSONString(formData));
            vmpInvUserMapper.update(vmpInvOrder);
            object.put("data",vmpInvOrder.getId());
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }
}

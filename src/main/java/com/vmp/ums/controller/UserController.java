package com.vmp.ums.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.imp.micro.service.oms.GetUserTeamUpStatusReq;
import com.imp.micro.service.oms.GetUserTeamUpStatusResp;
import com.imp.micro.service.oms.OmsGrpc;
import com.imp.micro.service.oms.UserTeamUpStatusVo;
import com.vmp.ums.service.ImpActivityUserService;
import com.vmp.ums.service.ImpUserRegisterService;
import com.vmp.ums.service.ImpUserService;
import com.vmp.ums.utils.ResultDTO;
import com.vmp.ums.utils.ResultInfoDTO;
import com.vmp.ums.utils.StringUtils;
import com.vmp.ums.utils.user.*;
import com.vmp.ums.utils.vo.InvitationUserInfoForOrderBo;
import com.vmp.ums.utils.vo.InvitationUserInfoForOrderVo;
import com.vmp.ums.utils.wx.WxPhoneService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Api(tags = "用户管理接口,user")
@RestController
public class UserController {
    @GrpcClient("imp-oms")
    OmsGrpc.OmsBlockingStub omsBlockingStub;
    private final ImpUserService userService;
    private final ImpUserService impUserService;
    private final ImpUserRegisterService impUserRegisterService;
    private final WxPhoneService wxPhoneService;
    private final RedisTemplate redisTemplate;
    private final ImpActivityUserService impActivityUserService;
    private static Logger logger = LoggerFactory.getLogger(UserController.class);
    public UserController(ImpUserService userService, ImpUserService impUserService, ImpUserRegisterService impUserRegisterService, WxPhoneService wxPhoneService, RedisTemplate redisTemplate, ImpActivityUserService impActivityUserService) {
        this.userService = userService;
        this.impUserService = impUserService;
        this.impUserRegisterService = impUserRegisterService;
        this.wxPhoneService = wxPhoneService;
        this.redisTemplate = redisTemplate;
        this.impActivityUserService = impActivityUserService;
    }

    @ApiOperation("用户登录注册")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/user/login"})
    public ResultInfoDTO impUserRegister(@RequestBody Optional<ImpUserLoginDTO> user){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            if(user.isPresent()){
                ImpUserLoginDTO impUser = user.get();
                String jsonString = JSON.toJSONString(impUser);
                logger.info("请求入参:{}",jsonString);
                JSONObject object = impUserRegisterService.createUser(impUser);
                resultInfoDTO.setData(object);
            } else {
                throw new Exception("参数为空");
            }
        }catch (RuntimeException e){
            resultInfoDTO.setCode("B0002");
            resultInfoDTO.setMsg(e.getMessage());
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
    }
    @ApiOperation("用户openid登录")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/user/openid/login"})
    public ResultInfoDTO impUserAutoLogin(@RequestBody Optional<ImpUserOpenidLoginDTO> user){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            if(user.isPresent()){
                ImpUserOpenidLoginDTO impUser = user.get();
                JSONObject object = impUserService.openidLogin(impUser);
                resultInfoDTO.setData(object);
            } else {
                throw new Exception("参数为空");
            }
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
    }
    @ApiOperation("手机号获取接口")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/user/phone"})
    public ResultInfoDTO impUserPhoneInfo(@RequestBody Optional<ImpUserPhoneInfoDTO> user){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            if(user.isPresent()){
                ImpUserPhoneInfoDTO impUser = user.get();
                String sessionKey = impUser.getSessionKey();
                String encryptedData = impUser.getEncryptedData();
                String iv = impUser.getIv();
                String phone = wxPhoneService.getPhoneNumber(sessionKey, encryptedData, iv);
                if(phone == null){
                    throw new RuntimeException("获取手机号失败");
                }
                JSONObject jo = JSON.parseObject(phone);
                JSONObject object = new JSONObject();
                object.put("phone",jo);
                resultInfoDTO.setData(object);
            } else {
                throw new Exception("参数为空");
            }
        } catch (RuntimeException e){
            resultInfoDTO.setCode("WX001");
            resultInfoDTO.setMsg(e.getMessage());
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
    }
    @ApiOperation("用户资料修改")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/user/update/info"})
    public ResultDTO impUserUpdateInfo(@RequestBody Optional<ImpUserInfoUpdateDTO> user, @RequestHeader("user-id") String activityUserId, @RequestHeader("openid") String openid){
        ResultDTO resultDTO = new ResultDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(user.isPresent()){
                long aUid = Long.parseLong(activityUserId);
                ImpUserInfoUpdateDTO impUser = user.get();
                impUserService.updateInfo(aUid,openid,impUser);
            } else {
               throw new Exception("参数为空");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("盲盒免登接口")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/user/xbox/login"})
    public ResultInfoDTO impUserXboxLogin(@RequestBody(required = false) ImpUserXboxLoginDTO user,
                                          @RequestHeader("openid") String openid) {
        // 1. 快速失败：参数基础校验
        if (user == null) {
            return ResultInfoDTO.error("B0001", "参数为空");
        }

        // 补充 header 参数
        user.setOpenid(openid);
        logger.info("免登入参:{}, openId:{}", JSON.toJSONString(user), openid);

        // 2. 业务参数校验
        if (StringUtils.isNullOrBlank(user.getOpenid())
                || user.getActivityType() <= 0
                || user.getAgentId() <= 0) { // 修正为 ||
            return ResultInfoDTO.error("B0001", "openid,代理人id,活动类型是必填项");
        }

        try {
            // 3. 将核心业务逻辑下沉到 Service 层 (建议新建一个方法处理这套组合拳)
            // 这里为了演示，我将原本散落在 Controller 的逻辑整理得更清晰
            return handleXboxLoginLogic(user);

        } catch (Exception e) {
            logger.error("免登异常", e);
            return ResultInfoDTO.error("B0001", e.getMessage());
        }
    }

    /**
     * 提取出来的核心业务逻辑 (建议放入 UserService)
     */
    private ResultInfoDTO handleXboxLoginLogic(ImpUserXboxLoginDTO user) throws Exception {
        // 1. RPC 调用：获取组团状态
        GetUserTeamUpStatusReq req = GetUserTeamUpStatusReq.newBuilder()
                .setOpenid(user.getOpenid())
                .build();
        GetUserTeamUpStatusResp resp = omsBlockingStub.getUserTeamUpStatus(req);

        // RPC 失败处理
        if (resp.getCode() != 0) {
            return ResultInfoDTO.error("B0001", resp.getMsg());
        }

        // 2. 核心登录逻辑
        JSONObject loginResult = userService.impUserXboxLogin(user);
        logger.info("免登结果:{}", JSON.toJSONString(loginResult));

        // 3. 异步/同步处理缓存 (Redis 逻辑优化)
        refreshUserTeamStatusCache(user.getOpenid(), resp.getDataList());

        // 4. 返回成功
        return ResultInfoDTO.success(loginResult);
    }

    /**
     * 刷新用户组团状态缓存
     * 逻辑：如果当前状态不是 "2" (终态)，则强制重置为 "1" (进行中) 并续期 6 小时
     * * @param openid 用户标识
     * @param statusList 从 RPC 获取的状态列表
     */
    private void refreshUserTeamStatusCache(String openid, List<UserTeamUpStatusVo> statusList) {
        // 1. 安全校验
        if (statusList == null || statusList.isEmpty()) {
            return;
        }

        for (UserTeamUpStatusVo data : statusList) {
            long impId = data.getImpId();
            String teamUpInfoKey = "team:up:status_" + openid + ":impId:" + impId;

            try {
                // 1. 获取缓存值
                Object cacheValue = redisTemplate.opsForValue().get(teamUpInfoKey);

                // 2. 将结果转为 Integer 处理
                Integer currentStatus = null;
                if (cacheValue instanceof Integer) {
                    currentStatus = (Integer) cacheValue;
                } else if (cacheValue instanceof String) {
                    currentStatus = Integer.parseInt((String) cacheValue);
                }

                // 3. 判断逻辑：如果不是终态 2 (包括 null 或 0, 1 等)
                if (currentStatus == null || currentStatus != 2) {
                    // 4. 显式存储为 Integer 类型数字 1
                    redisTemplate.opsForValue().set(teamUpInfoKey, 1, 6, TimeUnit.HOURS);

                    logger.info("更新用户组团缓存 - Key: {}, 状态设置为数字: 1", teamUpInfoKey);
                } else {
                    logger.debug("用户组团已是数字终态(2)，跳过更新 - Key: {}", teamUpInfoKey);
                }
            } catch (Exception e) {
                logger.error("刷新单条组团缓存异常 - Key: {}, Error: {}", teamUpInfoKey, e.getMessage());
            }
        }
    }

    /**
     * H5登录前查询活动配置
     * @param invitationId 活动ID (对应BMS的impId)
     */
    @ApiOperation("获取H5登录前活动配置")
    @CrossOrigin(origins = {"*"})
    @GetMapping("/getInvitationConfig")
    public ResultInfoDTO getInvitationConfig(@RequestParam("invitationId") Long invitationId, @RequestHeader(value = "user-id",required = false) String userId) {
        logger.info("H5请求活动配置信息, invitationId: {}, userId: {}", invitationId, userId);

        // 1. 参数基础校验
        if (invitationId == null || invitationId <= 0) {
            return ResultInfoDTO.error("40001", "活动ID无效");
        }

        if(userId==null){
            userId = "0";
        }

        long uid = Long.parseLong(userId);

        try {
            // 2. 调用 Service 层获取处理后的 JSONObject
            JSONObject configData = userService.getInvitationConfig(invitationId,uid);

            // 3. 使用你提供的 ResultInfoDTO.success 静态方法封装
            return ResultInfoDTO.success(configData.getJSONObject("data"));

        } catch (IllegalArgumentException e) {
            // 捕获 Service 中 throw 的异常（如 BMS 返回错误或活动不存在）
            logger.warn("查询活动配置业务异常: {}", e.getMessage());
            return ResultInfoDTO.error("40002", e.getMessage());
        } catch (Exception e) {
            // 捕获系统级异常（如 RPC 超时、空指针等）
            logger.error("查询活动配置系统故障", e);
            return ResultInfoDTO.error("50000", "系统繁忙，请稍后再试");
        }
    }

    @ApiOperation("代理人资料提交接口")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/invitation/data"})
    public ResultInfoDTO invitationData(@RequestBody Optional<InvitationUserInfoForOrderBo> info, @RequestHeader("user-id") String userId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(!info.isPresent()){
                throw new RuntimeException("代理人资料为空");
            }
            InvitationUserInfoForOrderBo invitationUserInfoForOrderBo = info.get();
            InvitationUserInfoForOrderVo invitationUserInfoForOrderVo = invitationUserInfoForOrderBo.getData();
            invitationUserInfoForOrderBo.setInvitation_user_id(Long.parseLong(userId));
            JSONObject object = impActivityUserService.saveInvitationUserInfo(invitationUserInfoForOrderBo.getInvitation_user_id(),invitationUserInfoForOrderVo);
            if(!object.getString("code").equals("00000")){
                throw new RuntimeException(object.getString("msg"));
            }
            resultDTO.setData(object.getJSONObject("data"));
            return resultDTO;
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
}

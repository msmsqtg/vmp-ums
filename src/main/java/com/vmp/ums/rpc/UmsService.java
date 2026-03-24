package com.vmp.ums.rpc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Timestamp;
import com.imp.micro.service.admin.AdminGrpc;
import com.imp.micro.service.admin.AgentInfoDTO;
import com.imp.micro.service.admin.GetAgentInfoByIdReq;
import com.imp.micro.service.admin.GetAgentInfoByIdResp;
import com.imp.micro.service.ums.*;
import com.vmp.ums.mapper.ImpActivityUserAccountInfoMapper;
import com.vmp.ums.mapper.ImpActivityUserAccountMapper;
import com.vmp.ums.mapper.ImpActivityUserMapper;
import com.vmp.ums.mapper.ImpActivityUserParentInfoMapper;
import com.vmp.ums.pojo.ImpActivityUser;
import com.vmp.ums.pojo.ImpActivityUserAccount;
import com.vmp.ums.pojo.ImpActivityUserParentInfo;
import com.vmp.ums.pojo.ImpUser;
import com.vmp.ums.service.ImpActivityUserService;
import com.vmp.ums.service.ImpUserBusinessService;
import com.vmp.ums.service.ImpUserService;
import com.vmp.ums.utils.*;
import com.vmp.ums.utils.user.ImpUserAccountDTO;
import com.vmp.ums.utils.user.ImpUserAccountInfoDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import com.vmp.ums.utils.wx.WxMiniDataService;
import com.vmp.ums.utils.PageUtils;
import com.vmp.ums.utils.StringUtils;
import com.vmp.ums.utils.TimeTool;
import com.vmp.ums.utils.TimestampConverter;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.client.inject.GrpcClient;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;

@GrpcService
public class UmsService extends UmsGrpc.UmsImplBase {
    @GrpcClient("imp-bms")
    AdminGrpc.AdminBlockingStub bmsBlockingStub;
    private final ImpActivityUserService impActivityUserService;
    private final ImpUserService impUserService;
    private final ImpActivityUserMapper activityUserMapper;
    private final WxMiniDataService wxMiniDataService;
    private final ImpActivityUserAccountMapper userAccountMapper;
    private final ImpActivityUserAccountInfoMapper userAccountInfoMapper;
    private final ImpActivityUserParentInfoMapper userParentInfoMapper;
    private final ImpUserBusinessService impUserBusinessService;
    ObjectMapper objectMapper = new ObjectMapper(); // 注入 ObjectMapper

    public UmsService(ImpActivityUserService impActivityUserService, ImpUserService impUserService, ImpActivityUserMapper activityUserMapper, WxMiniDataService wxMiniDataService, ImpActivityUserAccountMapper userAccountMapper, ImpActivityUserAccountInfoMapper userAccountInfoMapper, ImpActivityUserParentInfoMapper userParentInfoMapper, ImpUserBusinessService impUserBusinessService) {
        this.impActivityUserService = impActivityUserService;
        this.impUserService = impUserService;
        this.activityUserMapper = activityUserMapper;
        this.wxMiniDataService = wxMiniDataService;
        this.userAccountMapper = userAccountMapper;
        this.userAccountInfoMapper = userAccountInfoMapper;
        this.userParentInfoMapper = userParentInfoMapper;
        this.impUserBusinessService = impUserBusinessService;
    }

    @Override
    public void getUserInfo(GetUserInfoReq request, StreamObserver<GetUserInfoResp> responseObserver) {
        GetUserInfoResp.Builder builder = GetUserInfoResp.newBuilder();
        builder.setCode(0);
        try{
            ImpActivityUser activityUser = impActivityUserService.findById(request.getAUid());
            if(activityUser == null){
                throw new Exception("活动用户ID非法");
            }
            ImpUser au = impUserService.findOneById(activityUser.getUserId());
            if(au == null){
                throw new Exception("用户ID非法");
            }
            UserInfoDTO.Builder bd = UserInfoDTO.newBuilder();
            bd.setId(au.getId());
            if(au.getOpenid()!=null){
                bd.setOpenid(au.getOpenid());
            }
            bd.setSourceType(au.getSourceType());
            if(au.getSourceOpenid()!=null){
                bd.setSourceOpenid(au.getSourceOpenid());
            }
            if(au.getNickname()!=null){
                bd.setNickname(au.getNickname());
            }
            if(au.getPhone()!=null){
                bd.setPhone(au.getPhone());
            }
            if(au.getProfilePhoto()!=null){
                bd.setProfilePhoto(au.getProfilePhoto());
            }
            bd.setStatus(au.getStatus());
            bd.setImpId(activityUser.getImpId());
            builder.setData(bd.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getActivityUserInfo(GetActivityUserInfoReq request, StreamObserver<GetActivityUserInfoResp> responseObserver) {
        GetActivityUserInfoResp.Builder builder = GetActivityUserInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //查详情
            ImpActivityUser impActivityUser = impActivityUserService.findById(request.getAUid());
            if(impActivityUser == null){
                throw new Exception("活动用户ID非法");
            }
            ActivityUserInfoDTO.Builder bd = ActivityUserInfoDTO.newBuilder();
            bd.setId(impActivityUser.getId());
            bd.setUserId(impActivityUser.getUserId());
            bd.setImpId(impActivityUser.getImpId());
            if(!StringUtils.isNullOrBlank(impActivityUser.getUserActivityOpenid())){
                bd.setUserActivityOpenid(impActivityUser.getUserActivityOpenid());
            }
            if(!StringUtils.isNullOrBlank(impActivityUser.getPhone())){
                bd.setPhone(impActivityUser.getPhone());
            }
            if(!StringUtils.isNullOrBlank(impActivityUser.getName())){
                bd.setName(impActivityUser.getName());
            }
            builder.setData(bd.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getActivityUserInfoByOpenid(GetActivityUserInfoByOpenidReq request, StreamObserver<GetActivityUserInfoResp> responseObserver) {
        GetActivityUserInfoResp.Builder builder = GetActivityUserInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //根据openid查用户对应活动和活动用户id
            ImpActivityUser userMapper = activityUserMapper.findByOpenid(request.getOpenid());
            ActivityUserInfoDTO.Builder user = ActivityUserInfoDTO.newBuilder();
            user.setId(userMapper.getId());
            user.setUserId(userMapper.getUserId());
            user.setUserActivityOpenid(userMapper.getUserActivityOpenid());
            user.setImpId(userMapper.getImpId());
            if(!StringUtils.isNullOrBlank(userMapper.getPhone())){
                user.setPhone(userMapper.getPhone());
            }
            builder.setData(user);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void decryptWxMiniEncryptedData(DecryptWxMiniEncryptedDataReq request, StreamObserver<DecryptWxMiniEncryptedDataResp> responseObserver) {
        DecryptWxMiniEncryptedDataResp.Builder builder = DecryptWxMiniEncryptedDataResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            String sessionKey = request.getSessionKey();
            String encryptedData = request.getEncryptedData();
            String iv = request.getIv();
            String run = wxMiniDataService.getData(sessionKey, encryptedData, iv);
            if(run == null){
                throw new RuntimeException("获取步数失败");
            }
            JSONObject jo = JSON.parseObject(run);
            JSONArray stepInfoList = jo.getJSONArray("stepInfoList");
            if(stepInfoList!=null&&stepInfoList.size()>0){
                for(int i=0;i<stepInfoList.size();i++){
                    JSONObject obj = stepInfoList.getJSONObject(i);
                    WxMiniDataDTO.Builder stepData = WxMiniDataDTO.newBuilder();
                    stepData.setStep(obj.getIntValue("step"));
                    Timestamp t = TimestampConverter.toProtobufTimestamp(obj.getTimestamp("timestamp"));
                    stepData.setTimestamp(t);
                    builder.addData(stepData);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserAvailableRun(GetUserAvailableRunReq request, StreamObserver<GetUserAvailableRunResp> responseObserver) {
        GetUserAvailableRunResp.Builder builder = GetUserAvailableRunResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long uid = request.getUid();
            ImpActivityUserAccount account = userAccountMapper.findOneByUid(uid);
            if(account==null){
                throw new Exception("用户账户信息异常，请先完善信息");
            }
            UserRunInfoDTO.Builder data = UserRunInfoDTO.newBuilder();
            data.setId(account.getId());
            data.setActivityUserId(account.getActivityUserId());
            data.setQty(account.getQty());
            data.setTotal(account.getTotal());
            builder.setData(data);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserAvailableRunDetail(GetUserAvailableRunDetailReq request, StreamObserver<GetUserAvailableRunDetailResp> responseObserver) {
        GetUserAvailableRunDetailResp.Builder builder = GetUserAvailableRunDetailResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long uid = request.getUid();
            List<ImpUserAccountDTO> runDetail = userAccountMapper.getUserTotalByType(uid);
            if(runDetail!=null&&runDetail.size()>0){
                for (ImpUserAccountDTO runData:runDetail) {
                    UserAvailableRunDetailDTO.Builder data= UserAvailableRunDetailDTO.newBuilder();
                    data.setType(runData.getType());
                    data.setQty(runData.getQty());
                    builder.addData(data);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void checkUserSignInStatusByDate(CheckUserSignInStatusByDateReq request, StreamObserver<CheckUserSignInStatusByDateResp> responseObserver) {
        CheckUserSignInStatusByDateResp.Builder builder = CheckUserSignInStatusByDateResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            java.sql.Timestamp sqlTimestamp = TimeTool.getCurrentTimestampInSeconds();
            Boolean res = impActivityUserService.checkUserSignInStatusByTimestamp(request.getUid(),sqlTimestamp);
            builder.setData(res);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserSignRecordByImpId(GetUserSignRecordByImpIdReq request, StreamObserver<GetUserSignRecordByImpIdResp> responseObserver) {
        GetUserSignRecordByImpIdResp.Builder builder = GetUserSignRecordByImpIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            List<ImpUserAccountInfoDTO> list = userAccountInfoMapper.getScrollingTextByImpId(request.getImpId());
            for (ImpUserAccountInfoDTO item: list) {
                UserSignRecordDTO.Builder data = UserSignRecordDTO.newBuilder();
                if(!StringUtils.isNullOrBlank(item.getName())){
                    data.setName(item.getName());
                }
                if(!StringUtils.isNullOrBlank(item.getPhone())){
                    data.setPhone(item.getPhone());
                }
                if(item.getCreateTime()!=null){
                    Timestamp t = TimestampConverter.toProtobufTimestamp(item.getCreateTime());
                    data.setCreateTime(t);
                }
                builder.addData(data);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserTypeByUid(GetUserTypeByUidReq request, StreamObserver<GetUserTypeByUidResp> responseObserver) {
        GetUserTypeByUidResp.Builder builder = GetUserTypeByUidResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityUserParentInfo userParentInfo = userParentInfoMapper.findOneByUid(request.getUid());
            if(userParentInfo!=null&&userParentInfo.getId()>0){
                UserTypeInfoDTO.Builder data = UserTypeInfoDTO.newBuilder();
                data.setType((int) userParentInfo.getActivityUserType());
                data.setInviterId(userParentInfo.getInviterId());
                builder.setData(data);
            } else {
                throw new RuntimeException("用户信息查询异常");
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void userSignInQtyUpdate(UserSignInQtyUpdateReq request, StreamObserver<UserSignInQtyUpdateResp> responseObserver) {
        UserSignInQtyUpdateResp.Builder builder = UserSignInQtyUpdateResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpUserSignInDataBO signIn = new ImpUserSignInDataBO();
            //判断用户身份
            signIn.setType(3);
            signIn.setQty(request.getQty());
            impUserBusinessService.userAccountInfoAdd(request.getUid(), signIn);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserAgentIdByUid(GetUserAgentIdByUidReq request, StreamObserver<GetUserAgentIdByUidResp> responseObserver) {
        GetUserAgentIdByUidResp.Builder builder = GetUserAgentIdByUidResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityUserParentInfo parentInfo = userParentInfoMapper.findOneByUid(request.getUid());
            if(parentInfo==null){
                throw new RuntimeException("用户邀请人查询失败");
            }
            if(parentInfo.getActivityUserType()==1){
                builder.setData(parentInfo.getInviterId());
            } else if(parentInfo.getActivityUserType()==2){
                //团员的话找到团长
                long inviterId = parentInfo.getInviterId();
                ImpActivityUserParentInfo inviterInfo = userParentInfoMapper.findOneByUid(inviterId);
                if(parentInfo==null){
                    throw new RuntimeException("用户邀请人查询失败");
                }
                if(inviterInfo.getActivityUserType()!=1){
                    throw new RuntimeException("邀请人身份异常");
                }
                builder.setData(inviterInfo.getInviterId());
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserAgentInfoByUid(GetUserAgentInfoByUidReq request, StreamObserver<GetUserAgentInfoByUidResp> responseObserver) {
        GetUserAgentInfoByUidResp.Builder builder = GetUserAgentInfoByUidResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityUserParentInfo parentInfo = userParentInfoMapper.findOneByUid(request.getUid());
            if(parentInfo==null){
                throw new RuntimeException("用户邀请人查询失败");
            }
            if(parentInfo.getActivityUserType()==2){
                //团员的话找到团长
                long inviterId = parentInfo.getInviterId();
                ImpActivityUserParentInfo inviterInfo = userParentInfoMapper.findOneByUid(inviterId);
                if(parentInfo==null){
                    throw new RuntimeException("用户邀请人查询失败");
                }
                if(inviterInfo.getActivityUserType()!=1){
                    throw new RuntimeException("邀请人身份异常");
                }
                parentInfo = inviterInfo;
            }
            String parentInfoObj = objectMapper.writeValueAsString(parentInfo);
            builder.setData(parentInfoObj);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getAgentTotalInfo(GetAgentTotalInfoReq request, StreamObserver<GetAgentTotalInfoResp> responseObserver) {
        GetAgentTotalInfoResp.Builder builder = GetAgentTotalInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            PageUtils.PageResult result = PageUtils.getPageResult((int)request.getPageIndex(), (int)request.getPageSize(),
                    () -> userParentInfoMapper.getAgentTotalInfo(request.getImpId()));
            JSONObject obj = (JSONObject) JSONObject.toJSON(result);
            builder.setData(obj.toString());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getAgentTotalInfoByOpenid(GetAgentTotalInfoByOpenidReq request, StreamObserver<GetAgentTotalInfoByOpenidResp> responseObserver) {
        GetAgentTotalInfoByOpenidResp.Builder builder = GetAgentTotalInfoByOpenidResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpUserAccountDTO item = userParentInfoMapper.getAgentTotalByAid(request.getImpId(),request.getOpenid());
            if(item!=null){
                SignInQtyDataDTO.Builder data = SignInQtyDataDTO.newBuilder();
                if(!StringUtils.isNullOrBlank(item.getName())){
                    data.setName(item.getName());
                }
                if(item.getQty()!=null){
                    data.setQty(item.getQty());
                }
                if(item.getType()!=null){
                    data.setType(item.getType());
                }
                //计算总排名
                List<ImpUserAccountDTO> list = userParentInfoMapper.getAgentTotalInfo(request.getImpId());
                OptionalInt indexByProperty = IntStream.range(0, list.size())
                        .filter(i -> list.get(i).getOpenid().equals(item.getOpenid()))
                        .findFirst();
                data.setSort(indexByProperty.getAsInt()+1);
                if(!StringUtils.isNullOrBlank(item.getAgentCode())){
                    data.setAgentCode(item.getAgentCode());
                }
                builder.setData(data);
            } else {
                SignInQtyDataDTO.Builder data = SignInQtyDataDTO.newBuilder();
                //查询代理人信息
                GetAgentInfoByIdReq.Builder agentReq = GetAgentInfoByIdReq.newBuilder();
                agentReq.setAgentId(request.getAgentId());
                agentReq.setAgentActivityId(request.getImpId());
                GetAgentInfoByIdResp.Builder agentRes = bmsBlockingStub.getAgentInfoById(agentReq.build()).toBuilder();
                if (agentRes.getCode()!=0) {
                    throw new RuntimeException(agentRes.getMsg());
                }
                AgentInfoDTO.Builder agentInfo = agentRes.getData().toBuilder();
                if(!StringUtils.isNullOrBlank(agentInfo.getName())){
                    data.setName(agentInfo.getName());
                }
                if(!StringUtils.isNullOrBlank(agentInfo.getNumericWord())){
                    data.setAgentCode(agentInfo.getNumericWord());
                }
                builder.setData(data);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getOrgTotalInfo(GetOrgTotalInfoReq request, StreamObserver<GetOrgTotalInfoResp> responseObserver) {
        GetOrgTotalInfoResp.Builder builder = GetOrgTotalInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            PageUtils.PageResult result = PageUtils.getPageResult((int)request.getPageIndex(), (int)request.getPageSize(),
                    () -> userParentInfoMapper.getOrgTotalInfo(request.getImpId()));
            JSONObject obj = (JSONObject) JSONObject.toJSON(result);
            builder.setData(obj.toString());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getLeaderTotalInfo(GetAgentTotalInfoReq request, StreamObserver<GetAgentTotalInfoResp> responseObserver) {
        GetAgentTotalInfoResp.Builder builder = GetAgentTotalInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            PageUtils.PageResult result = PageUtils.getPageResult((int)request.getPageIndex(), (int)request.getPageSize(),
                    () -> userParentInfoMapper.getLeaderTotalInfo(request.getImpId(),request.getOpenid()));
            JSONObject obj = (JSONObject) JSONObject.toJSON(result);
            builder.setData(obj.toString());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserSignInList(GetUserSignInListReq request, StreamObserver<GetUserSignInListResp> responseObserver) {
        GetUserSignInListResp.Builder builder = GetUserSignInListResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            JSONObject object = impActivityUserService.getUserSignInList((int) request.getImpId(),request.getPhone(),request.getAgentCode(),request.getStartTime(),request.getEndTime(), (int) request.getAccountId(),request.getAgentNamesList(),request.getExport(), (int) request.getPageIndex(), (int) request.getPageSize());
            builder.setData(object.toString());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getUserAccountList(GetUserAccountListReq request, StreamObserver<GetUserAccountListResp> responseObserver) {
        GetUserAccountListResp.Builder builder = GetUserAccountListResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            JSONObject object = impActivityUserService.getUserAccountList((int) request.getImpId(),request.getPhone(),request.getAgentCode(),request.getAgentNamesList(),request.getType(),request.getExport(), (int) request.getPageIndex(), (int) request.getPageSize());
            builder.setData(object.toString());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getOrgTotalInfoByName(GetOrgTotalInfoByNameReq request, StreamObserver<GetOrgTotalInfoByNameResp> responseObserver) {
        GetOrgTotalInfoByNameResp.Builder builder = GetOrgTotalInfoByNameResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpUserAccountDTO item = userParentInfoMapper.getAgentOrgTotalByAid(request.getImpId(),request.getOrgName());
            if(item!=null){
                SignInQtyDataDTO.Builder data = SignInQtyDataDTO.newBuilder();
                if(!StringUtils.isNullOrBlank(item.getName())){
                    data.setName(item.getName());
                }
                if(item.getQty()!=null){
                    data.setQty(item.getQty());
                }
                if(item.getType()!=null){
                    data.setType(item.getType());
                }
                //计算总排名
                List<ImpUserAccountDTO> list = userParentInfoMapper.getOrgTotalInfo(request.getImpId());
                OptionalInt indexByProperty = IntStream.range(0, list.size())
                        .filter(i -> list.get(i).getName().equals(item.getName()))
                        .findFirst();
                data.setSort(indexByProperty.getAsInt()+1);
                if(!StringUtils.isNullOrBlank(item.getAgentCode())){
                    data.setAgentCode(item.getAgentCode());
                }
                builder.setData(data);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }
}

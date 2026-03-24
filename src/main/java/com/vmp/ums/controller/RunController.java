package com.vmp.ums.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.service.ImpUserBusinessService;
import com.vmp.ums.utils.JsonUtils;
import com.vmp.ums.utils.ResultInfoDTO;
import com.vmp.ums.utils.user.ImpUserPhoneInfoDTO;
import com.vmp.ums.utils.user.ImpUserSignInDataBO;
import com.vmp.ums.utils.user.ImpUserSignInReqDTO;
import com.vmp.ums.utils.wx.WxMiniDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Api(tags = "健步走接口,run")
@RestController
public class RunController {
    private final WxMiniDataService wxMiniDataService;
    private final ImpUserBusinessService impUserBusinessService;
    public RunController(WxMiniDataService wxMiniDataService, ImpUserBusinessService impUserBusinessService) {
        this.wxMiniDataService = wxMiniDataService;
        this.impUserBusinessService = impUserBusinessService;
    }
    private static Logger logger = LoggerFactory.getLogger(RunController.class);
    @ApiOperation("步数获取接口")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/user/run"})
    public ResultInfoDTO impUserRunInfo(@RequestBody Optional<ImpUserPhoneInfoDTO> user){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            if(user.isPresent()){
                ImpUserPhoneInfoDTO impUser = user.get();
                String sessionKey = impUser.getSessionKey();
                String encryptedData = impUser.getEncryptedData();
                String iv = impUser.getIv();
                String run = wxMiniDataService.getData(sessionKey, encryptedData, iv);
                if(run == null){
                    throw new RuntimeException("获取步数失败");
                }
                logger.info("步数获取入参:{}",impUser);
                JSONObject jo = JSON.parseObject(run);
                JSONArray stepInfoList = jo.getJSONArray("stepInfoList");
                JSONObject object = new JSONObject();
                if(stepInfoList!=null&&stepInfoList.size()>0){
                    JSONObject step = JsonUtils.getLastJSONObject(stepInfoList);
                    object.put("step",step.getIntValue("step"));
                }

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
    @ApiOperation("打卡接口")
    @RequestMapping(method = RequestMethod.POST,value = {"/user/sign/in"})
    public ResultInfoDTO impUserSignIn(@RequestHeader("user-id") String activityUserId,
                                       @RequestBody Optional<ImpUserSignInReqDTO> signInReq){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            ImpUserSignInReqDTO data = signInReq.get();
            long uid = Long.parseLong(activityUserId);
            ImpUserSignInDataBO signIn = new ImpUserSignInDataBO();
            //判断用户身份
            signIn.setType(1);

            //获取用户步数
            String sessionKey = data.getSessionKey();
            String encryptedData = data.getEncryptedData();
            String iv = data.getIv();
            String run = wxMiniDataService.getData(sessionKey, encryptedData, iv);
            if(run == null){
                throw new RuntimeException("获取步数失败");
            }
            JSONObject jo = JSON.parseObject(run);
            JSONArray stepInfoList = jo.getJSONArray("stepInfoList");
            int qty = 0;
            if(stepInfoList!=null&&stepInfoList.size()>0){
                JSONObject step = JsonUtils.getLastJSONObject(stepInfoList);
                qty = step.getIntValue("step");
            }
            signIn.setQty(qty);
            impUserBusinessService.userAccountInfoAdd(uid,signIn);
            JSONObject obj = new JSONObject();
            obj.put("step",qty);
            resultInfoDTO.setData(obj);
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
        }
    @ApiOperation("用户打卡记录")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET,value = {"/user/run/list"})
    public ResultInfoDTO impUserUseableRunInfo(@RequestHeader("user-id") String activityUserId,
                                               @RequestParam(name = "type", required = false) Integer type,
                                               @RequestParam(name = "year", required = false) Integer year,
                                               @RequestParam(name = "month", required = false) Integer month,
                                               @RequestParam(name = "pageIndex", required = false) Integer pageIndex,
                                               @RequestParam(name = "pageSize", required = false) Integer pageSize){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{
            if(type==null){
                type = 0;
            }
            if(pageIndex==null){
                pageIndex = 1;
            }
            if(pageSize==null){
                pageSize = 10;
            }
            long uid = Long.parseLong(activityUserId);
            JSONObject object = impUserBusinessService.userAccountLogList(uid,type,year,month,pageIndex,pageSize);
            resultInfoDTO.setData(object);
        } catch (RuntimeException e){
            resultInfoDTO.setCode("WX001");
            resultInfoDTO.setMsg(e.getMessage());
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
    }

    @ApiOperation("团长未打卡团员数据")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET,value = {"/user/run/pending/list"})
    public ResultInfoDTO impUserPendingRunInfo(@RequestHeader("user-id") String activityUserId,
                                               @RequestParam(name = "impId") Integer impId,
                                               @RequestParam(name = "pageIndex", required = false) Integer pageIndex,
                                               @RequestParam(name = "pageSize", required = false) Integer pageSize){
        ResultInfoDTO resultInfoDTO = new ResultInfoDTO();
        resultInfoDTO.setCode("00000");
        resultInfoDTO.setMsg("操作成功");
        try{

            if(pageIndex==null){
                pageIndex = 1;
            }
            if(pageSize==null){
                pageSize = 10;
            }
            long uid = Long.parseLong(activityUserId);
            JSONObject object = impUserBusinessService.impActivityPendingMemberList(impId,uid,pageIndex,pageSize);
            resultInfoDTO.setData(object);
        }catch (Exception e){
            resultInfoDTO.setCode("B0001");
            resultInfoDTO.setMsg(e.getMessage());
        }
        return resultInfoDTO;
    }
}

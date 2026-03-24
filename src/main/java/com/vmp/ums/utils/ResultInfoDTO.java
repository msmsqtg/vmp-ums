package com.vmp.ums.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ResultInfoDTO {
    private String code;
    private String msg;
    private JSONObject data;


    /**
     * 成功响应的静态构造方法
     * @param data 业务数据 (JSONObject)
     */
    public static ResultInfoDTO success(JSONObject data) {
        ResultInfoDTO result = new ResultInfoDTO();
        result.setCode("00000");
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 失败响应的静态构造方法
     * @param code 错误码
     * @param msg 错误消息
     */
    public static ResultInfoDTO error(String code, String msg) {
        ResultInfoDTO result = new ResultInfoDTO();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}

package com.vmp.ums.utils.wx;

import com.alibaba.fastjson.JSONObject;
import com.vmp.ums.utils.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class WeiXinService {
    private String appid;
    private String secret;
    private static Logger logger = LoggerFactory.getLogger(WeiXinService.class);

    public void setAppid(String appid){
        this.appid = appid;
    }

    public void setSecret(String secret){
        this.secret = secret;
    }

    public JSONObject getOpenid(int type,String code) {//type 1 小程序 2 服务号
        String url = "";
        if(type == 1){
            url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appid + "&secret=" + secret + "&js_code=" + code + "&grant_type=authorization_code";
        } else if (type == 2) {
            url = "https://api.weixin.qq.com/sns/oauth2/access_token?appid="+ appid +"&secret="+ secret +"&code="+ code +"&grant_type=authorization_code";
        }
        if(StringUtils.isNullOrBlank(url)){
            logger.error("获取openid失败：{}","链接异常");
            return null;
        }
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(url);
        try {
            CloseableHttpResponse response = httpClient.execute(httpGet);
            HttpEntity entity = response.getEntity();
            String result = EntityUtils.toString(entity);
            JSONObject jsonObject = JSONObject.parseObject(result);
            logger.info("获取openid成功:{}",jsonObject.toJSONString());
            if (!jsonObject.containsKey("openid")) {
                // 处理错误情况，例如返回 null 或抛出异常
                logger.error("获取openid失败：{}", jsonObject.toJSONString());
            }
            return jsonObject;
        } catch (IOException e) {
            logger.error("获取openid失败：{}",e);
            e.printStackTrace();
            return null;
        } finally {
            try {
                httpClient.close();
            } catch (IOException e) {
                logger.error("获取openid失败：{}",e);
                e.printStackTrace();
            }
        }
    }
}

package com.lzwq.offers_backend.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lzwq.offers_backend.common.Result;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/wechat")
public class WeChatLoginController {

    @Value("${wechat.miniapp.appId}")
    private String appId;

    @Value("${wechat.miniapp.appSecret}")
    private String appSecret;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String code) {
        if (code == null || code.isEmpty()) {
            return Result.error("缺少微信登录 code");
        }

        String url = "https://api.weixin.qq.com/sns/jscode2session" +
                "?appid=" + appId +
                "&secret=" + appSecret +
                "&js_code=" + code +
                "&grant_type=authorization_code";

        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(url);
        try {
            HttpResponse response = httpClient.execute(httpGet);
            if (response.getStatusLine().getStatusCode() == 200) {
                String body = EntityUtils.toString(response.getEntity());
                Map<String, Object> result = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {});
                if (result.containsKey("errcode") && !"0".equals(String.valueOf(result.get("errcode")))) {
                    return Result.error(String.valueOf(result.getOrDefault("errmsg", "微信登录失败")));
                }
                return Result.success(result);
            }
            return Result.error("微信登录失败，HTTP " + response.getStatusLine().getStatusCode());
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("微信登录失败：" + e.getMessage());
        } finally {
            try {
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

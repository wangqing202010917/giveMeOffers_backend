package com.lzwq.offers_backend.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipaySystemOauthTokenRequest;
import com.alipay.api.request.AlipayUserInfoShareRequest;
import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.alipay.api.response.AlipayUserInfoShareResponse;
import com.lzwq.offers_backend.common.JwtUtils;
import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.config.AlipayConfig;
import com.lzwq.offers_backend.dto.AuthResponse;
import com.lzwq.offers_backend.entity.User;
import com.lzwq.offers_backend.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/alipay")
public class AlipayController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private AlipayConfig alipayConfig;

    @GetMapping("/auth")
    public Result<Map<String, String>> getAlipayAuthUrl() {
        try {
            String redirectUri = URLEncoder.encode(alipayConfig.getReturnUrl(), StandardCharsets.UTF_8.name());
            String authUrl = "https://openauth-sandbox.dl.alipaydev.com/oauth2/publicAppAuthorize.htm"
                    + "?app_id=" + alipayConfig.getAppId()
                    + "&scope=auth_user"
                    + "&redirect_uri=" + redirectUri;
            Map<String, String> result = new HashMap<>();
            result.put("authUrl", authUrl);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取支付宝授权链接失败");
        }
    }

    @PostMapping("/callback")
    public Result<AuthResponse> alipayCallback(@RequestBody AlipayCallbackRequest request) {
        try {
            User user = fetchAndSaveAlipayUser(request.getAuthCode());
            return Result.success(buildAuthResponse(user));
        } catch (Exception e) {
            return Result.error("支付宝登录失败：" + e.getMessage());
        }
    }

    @GetMapping("/callback")
    public Result<AuthResponse> alipayCallbackGet(@RequestParam("auth_code") String code) {
        try {
            User user = fetchAndSaveAlipayUser(code);
            return Result.success(buildAuthResponse(user));
        } catch (Exception e) {
            return Result.error("支付宝登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/notify")
    public String alipayNotify(@RequestParam Map<String, String> params) {
        return "success";
    }

    @PostMapping("/login")
    public Result<AuthResponse> alipayLogin(@RequestBody AlipayLoginRequest request) {
        User user = userService.getUserByAlipayOpenid(request.getAlipayOpenid());
        if (user == null) {
            user = new User();
            user.setAlipayOpenid(request.getAlipayOpenid());
        }
        user.setNickName(request.getNickName());
        user.setAvatarUrl(request.getAvatarUrl());
        user.setGender(request.getGender());
        user.setRole(user.getRole() == null ? "USER" : user.getRole());
        user = userService.createOrUpdateUser(user);
        return Result.success(buildAuthResponse(user));
    }

    private User fetchAndSaveAlipayUser(String authCode) throws AlipayApiException {
        if (authCode == null || authCode.isEmpty()) {
            throw new IllegalArgumentException("缺少授权码");
        }

        AlipaySystemOauthTokenRequest tokenRequest = new AlipaySystemOauthTokenRequest();
        tokenRequest.setCode(authCode);
        tokenRequest.setGrantType("authorization_code");
        AlipaySystemOauthTokenResponse tokenResponse = alipayClient.execute(tokenRequest);
        if (!tokenResponse.isSuccess()) {
            throw new IllegalStateException(tokenResponse.getMsg());
        }

        AlipayUserInfoShareRequest userInfoRequest = new AlipayUserInfoShareRequest();
        AlipayUserInfoShareResponse userInfoResponse = alipayClient.execute(userInfoRequest, tokenResponse.getAccessToken());
        if (!userInfoResponse.isSuccess()) {
            throw new IllegalStateException(userInfoResponse.getMsg());
        }

        User user = userService.getUserByAlipayOpenid(tokenResponse.getUserId());
        if (user == null) {
            user = new User();
            user.setAlipayOpenid(tokenResponse.getUserId());
        }
        user.setNickName(userInfoResponse.getNickName());
        user.setAvatarUrl(userInfoResponse.getAvatar());
        user.setGender("F".equals(userInfoResponse.getGender()) ? 2 : "M".equals(userInfoResponse.getGender()) ? 1 : 0);
        user.setRole(user.getRole() == null ? "USER" : user.getRole());
        return userService.createOrUpdateUser(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtils.generateToken(user.getId(), user.getAlipayOpenid(), user.getRole());
        user.setPassword(null);
        return new AuthResponse(token, user);
    }

    @Data
    static class AlipayCallbackRequest {
        private String authCode;
        private String state;
    }

    @Data
    static class AlipayLoginRequest {
        private String alipayOpenid;
        private String nickName;
        private String avatarUrl;
        private Integer gender;
    }
}

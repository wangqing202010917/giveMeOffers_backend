package com.lzwq.offers_backend.service;

import java.util.Map;

public interface QrcodeService {

    /**
     * 生成登录二维码
     * @return 包含二维码图片Base64字符串和唯一token的Map
     */
    Map<String, String> generateLoginQrcode();

    /**
     * 扫描二维码
     * @param token 二维码token
     * @param openid 用户openid
     * @return 是否扫描成功
     */
    boolean scanQrcode(String token, String openid);

    /**
     * 确认登录
     * @param token 二维码token
     * @param confirm 是否确认登录
     * @return 是否确认成功
     */
    boolean confirmLogin(String token, boolean confirm);

    /**
     * 查询二维码状态
     * @param token 二维码token
     * @return 包含状态和JWT令牌的Map
     */
    Map<String, Object> getQrcodeStatus(String token);
}

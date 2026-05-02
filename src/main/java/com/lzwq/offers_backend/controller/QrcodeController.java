package com.lzwq.offers_backend.controller;

import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.service.QrcodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/qrcode")
@Api(tags = "二维码登录接口")
public class QrcodeController {

    @Autowired
    private QrcodeService qrcodeService;

    @ApiOperation("生成登录二维码")
    @GetMapping("/generate")
    public Result<Map<String, String>> generateLoginQrcode() {
        Map<String, String> result = qrcodeService.generateLoginQrcode();
        if (result != null) {
            return Result.success(result);
        } else {
            return Result.error("生成二维码失败");
        }
    }

    @ApiOperation("扫描二维码")
    @PostMapping("/scan")
    public Result<Boolean> scanQrcode(@RequestParam String token, @RequestParam String openid) {
        boolean success = qrcodeService.scanQrcode(token, openid);
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("扫描二维码失败");
        }
    }

    @ApiOperation("确认登录")
    @PostMapping("/confirm")
    public Result<Boolean> confirmLogin(@RequestParam String token, @RequestParam boolean confirm) {
        boolean success = qrcodeService.confirmLogin(token, confirm);
        if (success) {
            return Result.success(true);
        } else {
            return Result.error("确认登录失败");
        }
    }

    @ApiOperation("查询二维码状态")
    @GetMapping("/status/{token}")
    public Result<Map<String, Object>> getQrcodeStatus(@PathVariable String token) {
        Map<String, Object> status = qrcodeService.getQrcodeStatus(token);
        return Result.success(status);
    }
}

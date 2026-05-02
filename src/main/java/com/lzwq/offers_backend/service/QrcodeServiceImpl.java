package com.lzwq.offers_backend.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.lzwq.offers_backend.common.JwtUtils;
import com.lzwq.offers_backend.config.WebSocketHandler;
import com.lzwq.offers_backend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class QrcodeServiceImpl implements QrcodeService {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private WebSocketHandler webSocketHandler;

    // 二维码状态
    private static final String QRCODE_STATUS_UN_SCAN = "UN_SCAN";
    private static final String QRCODE_STATUS_SCANNED = "SCANNED";
    private static final String QRCODE_STATUS_CONFIRMED = "CONFIRMED";
    private static final String QRCODE_STATUS_CANCELLED = "CANCELLED";
    private static final String QRCODE_STATUS_EXPIRED = "EXPIRED";

    // 二维码过期时间（5分钟）
    private static final long QRCODE_EXPIRATION_TIME = 5 * 60;
    
    // 使用ConcurrentHashMap作为内存存储
    private static final Map<String, Map<String, Object>> qrcodeMap = new ConcurrentHashMap<>();
    
    // 定时清理过期二维码的线程池
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    
    // 静态初始化块，启动定时清理任务
    static {
        scheduler.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();
            qrcodeMap.forEach((token, info) -> {
                long createdTime = (long) info.get("createdTime");
                if (now - createdTime > QRCODE_EXPIRATION_TIME * 1000) {
                    qrcodeMap.remove(token);
                }
            });
        }, 0, 1, TimeUnit.MINUTES);
    }

    @Override
    public Map<String, String> generateLoginQrcode() {
        // 生成唯一token
        String token = UUID.randomUUID().toString().replace("-", "");
        
        // 构建二维码内容
        String qrcodeContent = "offers_backend:login:" + token;
        
        try {
            // 生成二维码
            BitMatrix bitMatrix = new MultiFormatWriter().encode(qrcodeContent, BarcodeFormat.QR_CODE, 200, 200);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            // 转换为Base64字符串
            String qrcodeBase64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
            
            // 存储二维码状态到内存
            Map<String, Object> qrcodeInfo = new HashMap<>();
            qrcodeInfo.put("status", QRCODE_STATUS_UN_SCAN);
            qrcodeInfo.put("createdTime", System.currentTimeMillis());
            qrcodeMap.put(token, qrcodeInfo);
            
            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("token", token);
            result.put("qrcode", qrcodeBase64);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean scanQrcode(String token, String openid) {
        // 检查二维码是否存在
        Map<String, Object> qrcodeInfo = qrcodeMap.get(token);
        if (qrcodeInfo == null) {
            return false;
        }
        
        // 获取二维码状态
        String status = (String) qrcodeInfo.get("status");
        
        // 只有未扫描状态才能被扫描
        if (QRCODE_STATUS_UN_SCAN.equals(status)) {
            // 更新二维码状态为已扫描
            qrcodeInfo.put("status", QRCODE_STATUS_SCANNED);
            qrcodeInfo.put("openid", openid);
            qrcodeMap.put(token, qrcodeInfo);
            
            // 发送WebSocket通知给前端
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "SCANNED");
            notification.put("status", QRCODE_STATUS_SCANNED);
            WebSocketHandler.sendMessage(token, notification);
            
            return true;
        }
        
        return false;
    }

    @Override
    public boolean confirmLogin(String token, boolean confirm) {
        try {
            // 检查二维码是否存在
            Map<String, Object> qrcodeInfo = qrcodeMap.get(token);
            if (qrcodeInfo == null) {
                return false;
            }
            
            // 获取二维码状态
            String status = (String) qrcodeInfo.get("status");
            
            // 只有已扫描状态才能被确认
            if (QRCODE_STATUS_SCANNED.equals(status)) {
                Map<String, Object> notification = new HashMap<>();
                
                if (confirm) {
                    // 更新二维码状态为已确认
                    qrcodeInfo.put("status", QRCODE_STATUS_CONFIRMED);
                    qrcodeMap.put(token, qrcodeInfo);
                    
                    // 发送WebSocket通知给前端
                    notification.put("type", "CONFIRMED");
                    notification.put("status", QRCODE_STATUS_CONFIRMED);
                    
                    // 获取用户信息
                    String openid = (String) qrcodeInfo.get("openid");
                    User user = userService.getUserByOpenid(openid);
                    if (user != null) {
                        String jwtToken = jwtUtils.generateToken(user.getId(), user.getOpenid(), user.getRole());
                        notification.put("token", jwtToken);
                        notification.put("user", user);
                    } else {
                        // 如果用户不存在，通知前端创建新用户
                        notification.put("error", "用户不存在，请先注册");
                    }
                } else {
                    // 更新二维码状态为已取消
                    qrcodeInfo.put("status", QRCODE_STATUS_CANCELLED);
                    qrcodeMap.put(token, qrcodeInfo);
                    
                    // 发送WebSocket通知给前端
                    notification.put("type", "CANCELLED");
                    notification.put("status", QRCODE_STATUS_CANCELLED);
                }
                
                // 发送WebSocket消息，忽略可能的网络异常
                try {
                    WebSocketHandler.sendMessage(token, notification);
                } catch (Exception e) {
                    // WebSocket消息发送失败不影响登录流程
                    e.printStackTrace();
                }
                
                return true;
            }
            
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Map<String, Object> getQrcodeStatus(String token) {
        // 检查二维码是否存在
        Map<String, Object> qrcodeInfo = qrcodeMap.get(token);
        if (qrcodeInfo == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", QRCODE_STATUS_EXPIRED);
            return result;
        }
        
        // 获取二维码状态
        String status = (String) qrcodeInfo.get("status");
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", status);
        
        // 如果已确认登录，获取JWT令牌
        if (QRCODE_STATUS_CONFIRMED.equals(status)) {
            String openid = (String) qrcodeInfo.get("openid");
            User user = userService.getUserByOpenid(openid);
            if (user != null) {
                String jwtToken = jwtUtils.generateToken(user.getId(), user.getOpenid(), user.getRole());
                result.put("token", jwtToken);
                result.put("user", user);
            }
        }
        
        return result;
    }
}

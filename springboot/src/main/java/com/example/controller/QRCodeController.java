package com.example.controller;

import com.example.common.Result;
import com.example.entity.QRCodeDTO;
import com.example.entity.QrCodeRequest;
import com.example.service.CheckInService;
import com.example.utils.QRCodeEncryptUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/qrCode")
public class QRCodeController {

    @Autowired
    private CheckInService checkInService;

    /**
     * 生成动态二维码（每分钟变化）
     */
    @PostMapping("/generate")
    public Result generate(@RequestBody QrCodeRequest request) {
        try {
            Long activityId = request.getActivityId();
            String type = request.getType();

            if (activityId == null || type == null) {
                return Result.error("参数错误");
            }

            if (!"signIn".equals(type) && !"signOut".equals(type)) {
                return Result.error("类型参数错误");
            }

            // 获取当前时间戳（精确到分钟）
            long currentMinute = System.currentTimeMillis() / 60000 * 60000;

            // 生成签名
            String signature = QRCodeEncryptUtil.generateSignature(activityId, type, currentMinute);

            // 准备要加密的数据
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put("activityId", activityId);
            dataMap.put("type", type);
            dataMap.put("timestamp", currentMinute);
            dataMap.put("signature", signature);

            // 将数据转为 JSON 字符串并加密
            String jsonData = String.format("{\"activityId\":%d,\"type\":\"%s\",\"timestamp\":%d,\"signature\":\"%s\"}",
                    activityId, type, currentMinute, signature);

            String encryptedData = QRCodeEncryptUtil.encrypt(jsonData);

            if (encryptedData == null) {
                return Result.error("二维码生成失败");
            }

            // 生成二维码图片
            String qrCodeImage = QRCodeEncryptUtil.generateQRCode(encryptedData, 300, 300);

            if (qrCodeImage == null) {
                return Result.error("二维码图片生成失败");
            }

            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("qrCode", "data:image/png;base64," + qrCodeImage);
            result.put("encryptedData", encryptedData);
            result.put("expireTime", currentMinute + 60000); // 过期时间（1 分钟后）
            result.put("currentTime", System.currentTimeMillis());

            return Result.success(result);
        } catch (Exception e) {
            log.error("生成二维码异常：{}", e.getMessage());
            return Result.error("生成二维码失败：" + e.getMessage());
        }
    }

    /**
     * 验证并签到/签退
     */
    @PostMapping("/checkIn")
    public Result checkIn(@RequestBody Map<String, String> params) {
        try {
            String encryptedData = params.get("encryptedData");

            if (encryptedData == null || encryptedData.isEmpty()) {
                return Result.error("无效的二维码");
            }

            // 解密数据
            String decryptedData = QRCodeEncryptUtil.decrypt(encryptedData);

            if (decryptedData == null) {
                return Result.error("二维码已损坏");
            }

            // 解析 JSON 数据（这里简单解析，实际可以用 Jackson）
            Long activityId = extractLongFromJson(decryptedData, "activityId");
            String type = extractStringFromJson(decryptedData, "type");
            Long timestamp = extractLongFromJson(decryptedData, "timestamp");
            String signature = extractStringFromJson(decryptedData, "signature");

            if (activityId == null || type == null || timestamp == null || signature == null) {
                return Result.error("二维码格式错误");
            }

            // 验证时间是否过期（超过 1 分钟）
            long currentMinute = System.currentTimeMillis() / 60000 * 60000;
            if (Math.abs(currentMinute - timestamp) > 60000) {
                return Result.error("二维码已过期，请刷新后重新扫描");
            }

            // 验证签名
            String expectedSignature = QRCodeEncryptUtil.generateSignature(activityId, type, timestamp);
            if (!expectedSignature.equals(signature)) {
                return Result.error("二维码验证失败");
            }

            // 执行签到/签退
            String userId = params.get("userId");
            if (userId == null) {
                return Result.error("用户信息缺失");
            }

            boolean success = checkInService.performCheckIn(activityId, userId, type);

            if (success) {
                String msg = "signIn".equals(type) ? "签到成功" : "签退成功";
                return Result.success(msg);
            } else {
                return Result.error("签到/签退失败");
            }

        } catch (Exception e) {
            log.error("签到/签退异常：{}", e.getMessage());
            return Result.error("操作失败：" + e.getMessage());
        }
    }

    // 辅助方法：从 JSON 中提取字段
    private Long extractLongFromJson(String json, String field) {
        try {
            String pattern = "\"" + field + "\":(\\d+)";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return Long.parseLong(m.group(1));
            }
        } catch (Exception e) {
            log.error("解析 JSON 失败：{}", e.getMessage());
        }
        return null;
    }

    private String extractStringFromJson(String json, String field) {
        try {
            String pattern = "\"" + field + "\":\"([^\"]+)\"";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception e) {
            log.error("解析 JSON 失败：{}", e.getMessage());
        }
        return null;
    }
}

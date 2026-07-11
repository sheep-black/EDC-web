package com.example.edcspring.service.Impl;

import com.example.edcspring.service.EmailVerificationService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final JavaMailSender mailSender;

    @Value("${email.from}")
    private String fromEmail;

    @Value("${email.code.expiration:300}")
    private long codeExpirationSeconds;

    // 验证码存储：email -> CodeEntry（code + 过期时间戳）
    private final ConcurrentHashMap<String, CodeEntry> codeStore = new ConcurrentHashMap<>();

    // 已验证邮箱集合（注册成功后移除）
    private final ConcurrentHashMap<String, Instant> verifiedEmails = new ConcurrentHashMap<>();

    // 发送频率限制：email -> 上次发送时间戳（防止 60 秒内重复发送）
    private final ConcurrentHashMap<String, Instant> sendRateLimitStore = new ConcurrentHashMap<>();

    private static final long RATE_LIMIT_SECONDS = 60;

    @Autowired
    public EmailVerificationServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public Map<String, Object> sendVerificationCode(String email) {
        Map<String, Object> result = new HashMap<>();

        if (email == null || email.isBlank()) {
            result.put("success", false);
            result.put("message", "Email address cannot be empty");
            return result;
        }

        // 频率限制：60 秒内不允许重复发送
        Instant lastSent = sendRateLimitStore.get(email);
        if (lastSent != null && Instant.now().minusSeconds(RATE_LIMIT_SECONDS).isBefore(lastSent)) {
            result.put("success", false);
            result.put("message", "Too frequent, please retry after " + RATE_LIMIT_SECONDS + " seconds");
            return result;
        }

        try {
            // 生成 6 位随机数字验证码
            String code = generateCode();
            Instant expireAt = Instant.now().plusSeconds(codeExpirationSeconds);

            // 存入内存
            codeStore.put(email.toLowerCase(), new CodeEntry(code, expireAt));
            sendRateLimitStore.put(email.toLowerCase(), Instant.now());

            // 发送邮件
            sendEmail(email, code);

            result.put("success", true);
            result.put("message", "Verification code sent, valid for " + (codeExpirationSeconds / 60) + " minutes");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Failed to send verification email, please try again later");
        }

        return result;
    }

    @Override
    public boolean verifyCode(String email, String code) {
        if (email == null || code == null) return false;

        CodeEntry entry = codeStore.get(email.toLowerCase());
        if (entry == null) return false;

        // 检查是否过期
        if (Instant.now().isAfter(entry.expireAt)) {
            codeStore.remove(email.toLowerCase());
            return false;
        }

        // 校验验证码
        if (entry.code.equals(code)) {
            codeStore.remove(email.toLowerCase());
            markEmailVerified(email);
            return true;
        }

        return false;
    }

    @Override
    public boolean isEmailVerified(String email) {
        if (email == null) return false;
        return verifiedEmails.containsKey(email.toLowerCase());
    }

    @Override
    public void markEmailVerified(String email) {
        if (email != null) {
            verifiedEmails.put(email.toLowerCase(), Instant.now());
        }
    }

    /**
     * 注册完成后调用，清除已验证标记（防止同一邮箱重复用于多次注册）
     */
    public void consumeVerifiedStatus(String email) {
        if (email != null) {
            verifiedEmails.remove(email.toLowerCase());
        }
    }

    // ==================== 私有方法 ====================

    private String generateCode() {
        int code = 100000 + (int) (Math.random() * 900000);
        return String.valueOf(code);
    }

    private void sendEmail(String toEmail, String code) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(new InternetAddress(fromEmail, "EDC Platform", "UTF-8"));
        helper.setTo(toEmail);
        helper.setSubject("【EDC Platform】Email Verification Code");
        long minutes = codeExpirationSeconds / 60;
        String htmlContent = """
                <div style="font-family: 'Segoe UI', 'Microsoft YaHei', Arial, sans-serif; max-width: 480px; margin: 0 auto; padding: 32px; background: #f9f9f9; border-radius: 8px;">
                    <h2 style="color: #333; margin-bottom: 8px;">Email Verification Code</h2>
                    <h3 style="color: #666; margin-top: 0; font-weight: normal; font-size: 14px;">\u90ae\u7bb1\u9a8c\u8bc1\u7801</h3>
                    <p style="font-size: 15px; color: #555; line-height: 1.6;">
                        You are registering on the EDC Platform. Your verification code is below.<br>
                        Please complete verification within <b>%d minutes</b>.
                    </p>
                    <p style="font-size: 14px; color: #888; line-height: 1.4;">
                        \u60a8\u6b63\u5728\u6ce8\u518c EDC \u5e73\u53f0\uff0c\u8bf7\u5728 <b>%d \u5206\u949f</b>\u5185\u5b8c\u6210\u9a8c\u8bc1\u3002
                    </p>
                    <div style="font-size: 36px; letter-spacing: 10px; color: #1677ff; font-weight: bold; margin: 28px 0; text-align: center;">
                        %s
                    </div>
                    <hr style="border: none; border-top: 1px solid #e0e0e0; margin: 20px 0;">
                    <p style="font-size: 12px; color: #999; line-height: 1.5;">
                        If you did not request this, please ignore this email.<br>
                        \u5982\u975e\u672c\u4eba\u64cd\u4f5c\uff0c\u8bf7\u5ffd\u7565\u6b64\u90ae\u4ef6\u3002
                    </p>
                </div>
                """.formatted(minutes, minutes, code);
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    /**
     * 定时清理过期验证码和验证状态（每 10 分钟执行一次）
     */
    @Scheduled(fixedRate = 600000)
    public void cleanExpiredEntries() {
        Instant now = Instant.now();

        // 清理过期验证码
        codeStore.entrySet().removeIf(entry -> now.isAfter(entry.getValue().expireAt));

        // 清理超过 30 分钟未注册的验证状态
        verifiedEmails.entrySet().removeIf(entry ->
                now.isAfter(entry.getValue().plusSeconds(1800)));

        // 清理超过 5 分钟的发送频率记录
        sendRateLimitStore.entrySet().removeIf(entry ->
                now.isAfter(entry.getValue().plusSeconds(300)));
    }

    // 验证码条目
    private static class CodeEntry {
        final String code;
        final Instant expireAt;

        CodeEntry(String code, Instant expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }
}

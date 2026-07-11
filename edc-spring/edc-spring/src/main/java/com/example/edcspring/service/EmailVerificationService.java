package com.example.edcspring.service;

import java.util.Map;

public interface EmailVerificationService {

    /**
     * 向指定邮箱发送验证码
     *
     * @param email 目标邮箱地址
     * @return 包含发送结果的 Map
     */
    Map<String, Object> sendVerificationCode(String email);

    /**
     * 校验邮箱验证码是否正确
     *
     * @param email 邮箱地址
     * @param code  用户输入的验证码
     * @return true=验证通过，false=验证失败或已过期
     */
    boolean verifyCode(String email, String code);

    /**
     * 检查邮箱是否已完成验证（用于注册流程）
     *
     * @param email 邮箱地址
     * @return true=已验证，false=未验证
     */
    boolean isEmailVerified(String email);

    /**
     * 标记邮箱为已验证状态
     *
     * @param email 邮箱地址
     */
    void markEmailVerified(String email);
}

package com.health.auth.service;

import com.health.common.dto.LoginDTO;
import com.health.common.dto.LoginResult;
import com.health.common.dto.RegisterDTO;
import com.health.common.dto.UserInfoDTO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginResult login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);

    /**
     * 退出登录
     */
    void logout(String token);

    /**
     * 获取当前用户信息
     */
    UserInfoDTO getUserInfo(Long userId);

    /**
     * 刷新Token
     */
    String refreshToken(String oldToken);
}

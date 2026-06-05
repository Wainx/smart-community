package com.community.module.user.service;

import com.community.module.auth.dto.LoginRequest;
import com.community.module.auth.dto.LoginResponse;
import com.community.module.auth.dto.RegisterRequest;

/**
 * 用户服务接口
 *
 * @author community
 */
public interface UserService {

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 登录响应（包含Token）
     */
    LoginResponse login(LoginRequest request);

    /**
     * 用户注册
     *
     * @param request 注册请求
     */
    void register(RegisterRequest request);
}

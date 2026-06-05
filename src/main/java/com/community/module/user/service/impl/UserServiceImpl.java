package com.community.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.constant.Constants;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.module.auth.dto.LoginRequest;
import com.community.module.auth.dto.LoginResponse;
import com.community.module.auth.dto.RegisterRequest;
import com.community.module.user.entity.User;
import com.community.module.user.entity.UserRole;
import com.community.module.user.mapper.RoleMapper;
import com.community.module.user.mapper.UserMapper;
import com.community.module.user.mapper.UserRoleMapper;
import com.community.module.user.service.UserService;
import com.community.security.JwtUtils;
import com.community.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现类
 *
 * @author community
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public UserServiceImpl(UserMapper userMapper, UserRoleMapper userRoleMapper,
                           RoleMapper roleMapper, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 使用 Spring Security 认证
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (Exception e) {
            log.error("登录认证失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // 2. 获取认证用户信息
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        // 3. 查询用户角色
        List<String> roles = roleMapper.getRoleKeysByUserId(loginUser.getUserId());

        // 4. 生成 JWT Token
        String token = jwtUtils.generateToken(
                loginUser.getUserId(),
                loginUser.getTenantId(),
                loginUser.getUsername(),
                roles.isEmpty() ? "" : roles.get(0)
        );

        log.info("用户登录成功: {}, userId: {}", loginUser.getUsername(), loginUser.getUserId());

        // 5. 返回登录响应
        return LoginResponse.builder()
                .token(token)
                .userId(loginUser.getUserId())
                .tenantId(loginUser.getTenantId())
                .username(loginUser.getUsername())
                .realName(loginUser.getRealName())
                .roles(roles)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 2. 检查手机号是否已存在
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, request.getPhone());
        count = userMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ResultCode.PHONE_ALREADY_EXISTS);
        }

        // 3. 创建用户
        User user = new User();
        user.setTenantId(request.getTenantId() != null ? request.getTenantId() : 1L); // 默认租户
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setStatus(Constants.USER_STATUS_ENABLE);
        userMapper.insert(user);

        // 4. 分配默认角色（居民）
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        // 查询居民角色ID
        LambdaQueryWrapper<com.community.module.user.entity.Role> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(com.community.module.user.entity.Role::getRoleKey, Constants.ROLE_RESIDENT)
                   .eq(com.community.module.user.entity.Role::getTenantId, user.getTenantId());
        com.community.module.user.entity.Role residentRole = roleMapper.selectOne(roleWrapper);
        if (residentRole != null) {
            userRole.setRoleId(residentRole.getId());
            userRoleMapper.insert(userRole);
        }

        log.info("用户注册成功: {}, userId: {}", user.getUsername(), user.getId());
    }
}

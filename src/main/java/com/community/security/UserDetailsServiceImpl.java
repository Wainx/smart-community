package com.community.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.common.constant.Constants;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.module.user.entity.User;
import com.community.module.user.mapper.UserMapper;
import com.community.module.user.mapper.UserRoleMapper;
import com.community.module.user.mapper.RoleMapper;
import com.community.module.user.mapper.PermissionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户认证服务实现
 *
 * @author community
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    public UserDetailsServiceImpl(UserMapper userMapper, UserRoleMapper userRoleMapper,
                                  RoleMapper roleMapper, PermissionMapper permissionMapper) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 2. 检查用户状态
        if (Constants.USER_STATUS_DISABLE.equals(user.getStatus())) {
            log.warn("账号已被禁用: {}", username);
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 3. 查询用户角色
        List<String> roles = roleMapper.getRoleKeysByUserId(user.getId());
        log.debug("用户 {} 角色: {}", username, roles);

        // 4. 查询用户权限
        List<String> permissions = permissionMapper.getPermissionKeysByUserId(user.getId());
        log.debug("用户 {} 权限: {}", username, permissions);

        // 5. 构建 LoginUser
        return new LoginUser(
                user.getId(),
                user.getTenantId(),
                user.getUsername(),
                user.getPassword(),
                user.getRealName(),
                user.getPhone(),
                roles,
                permissions
        );
    }
}

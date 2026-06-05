package com.community.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.user.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {

}

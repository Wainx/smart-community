package com.community.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}

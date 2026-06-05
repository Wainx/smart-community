package com.community.module.announcement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.announcement.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公告 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {

}

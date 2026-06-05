package com.community.module.announcement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.module.announcement.entity.AnnouncementRead;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公告已读记录 Mapper 接口
 *
 * @author community
 */
@Mapper
public interface AnnouncementReadMapper extends BaseMapper<AnnouncementRead> {

}

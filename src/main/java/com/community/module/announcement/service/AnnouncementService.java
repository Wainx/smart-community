package com.community.module.announcement.service;

import com.community.common.result.PageResult;
import com.community.module.announcement.dto.AnnouncementPublishDTO;
import com.community.module.announcement.dto.AnnouncementQueryDTO;
import com.community.module.announcement.vo.AnnouncementVO;

/**
 * 公告服务接口
 *
 * @author community
 */
public interface AnnouncementService {

    /**
     * 发布公告
     *
     * @param dto         公告信息
     * @param tenantId    租户ID
     * @param publisherId 发布人ID
     * @return 公告ID
     */
    Long publish(AnnouncementPublishDTO dto, Long tenantId, Long publisherId);

    /**
     * 编辑公告
     *
     * @param id  公告ID
     * @param dto 公告信息
     */
    void update(Long id, AnnouncementPublishDTO dto);

    /**
     * 删除公告
     *
     * @param id 公告ID
     */
    void delete(Long id);

    /**
     * 查询公告列表（用户端）
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @param dto      查询条件
     * @return 分页结果
     */
    PageResult<AnnouncementVO> getList(Long userId, Long tenantId, AnnouncementQueryDTO dto);

    /**
     * 查询公告详情
     *
     * @param id     公告ID
     * @param userId 用户ID
     * @return 公告详情
     */
    AnnouncementVO getDetail(Long id, Long userId);

    /**
     * 标记已读
     *
     * @param id     公告ID
     * @param userId 用户ID
     */
    void markAsRead(Long id, Long userId);

    /**
     * 查询未读数量
     *
     * @param userId   用户ID
     * @param tenantId 租户ID
     * @return 未读数量
     */
    Long getUnreadCount(Long userId, Long tenantId);
}

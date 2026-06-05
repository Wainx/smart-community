package com.community.module.announcement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.enums.AnnouncementStatus;
import com.community.common.enums.AnnouncementType;
import com.community.common.exception.BusinessException;
import com.community.common.result.PageResult;
import com.community.common.result.ResultCode;
import com.community.module.announcement.dto.AnnouncementPublishDTO;
import com.community.module.announcement.dto.AnnouncementQueryDTO;
import com.community.module.announcement.entity.Announcement;
import com.community.module.announcement.entity.AnnouncementRead;
import com.community.module.announcement.mapper.AnnouncementMapper;
import com.community.module.announcement.mapper.AnnouncementReadMapper;
import com.community.module.announcement.service.AnnouncementService;
import com.community.module.announcement.vo.AnnouncementVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 公告服务实现类
 *
 * @author community
 */
@Slf4j
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final AnnouncementReadMapper announcementReadMapper;

    public AnnouncementServiceImpl(AnnouncementMapper announcementMapper,
                                   AnnouncementReadMapper announcementReadMapper) {
        this.announcementMapper = announcementMapper;
        this.announcementReadMapper = announcementReadMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(AnnouncementPublishDTO dto, Long tenantId, Long publisherId) {
        Announcement announcement = new Announcement();
        announcement.setTenantId(tenantId);
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType());
        announcement.setPriority(dto.getPriority());
        announcement.setExpireTime(dto.getExpireTime());
        announcement.setStatus(AnnouncementStatus.PUBLISHED.getCode());
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setPublisherId(publisherId);

        announcementMapper.insert(announcement);

        log.info("公告发布成功: id={}, title={}", announcement.getId(), dto.getTitle());
        return announcement.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, AnnouncementPublishDTO dto) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.ANNOUNCEMENT_NOT_FOUND);
        }

        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType());
        announcement.setPriority(dto.getPriority());
        announcement.setExpireTime(dto.getExpireTime());

        announcementMapper.updateById(announcement);

        log.info("公告更新成功: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.ANNOUNCEMENT_NOT_FOUND);
        }

        // 删除公告已读记录
        LambdaQueryWrapper<AnnouncementRead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementRead::getAnnouncementId, id);
        announcementReadMapper.delete(wrapper);

        // 删除公告
        announcementMapper.deleteById(id);

        log.info("公告删除成功: id={}", id);
    }

    @Override
    public PageResult<AnnouncementVO> getList(Long userId, Long tenantId, AnnouncementQueryDTO dto) {
        Page<Announcement> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getTenantId, tenantId)
                .eq(Announcement::getStatus, AnnouncementStatus.PUBLISHED.getCode());

        if (dto.getType() != null) {
            wrapper.eq(Announcement::getType, dto.getType());
        }
        if (dto.getKeyword() != null) {
            wrapper.and(w -> w.like(Announcement::getTitle, dto.getKeyword())
                    .or()
                    .like(Announcement::getContent, dto.getKeyword()));
        }

        wrapper.orderByDesc(Announcement::getPriority)
                .orderByDesc(Announcement::getPublishTime);

        announcementMapper.selectPage(page, wrapper);

        // 查询用户已读的公告ID
        LambdaQueryWrapper<AnnouncementRead> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(AnnouncementRead::getUserId, userId);
        Set<Long> readIds = announcementReadMapper.selectList(readWrapper).stream()
                .map(AnnouncementRead::getAnnouncementId)
                .collect(Collectors.toSet());

        // 转换VO
        List<AnnouncementVO> records = page.getRecords().stream()
                .map(a -> convertToVO(a, readIds.contains(a.getId())))
                .toList();

        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public AnnouncementVO getDetail(Long id, Long userId) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.ANNOUNCEMENT_NOT_FOUND);
        }

        // 查询是否已读
        LambdaQueryWrapper<AnnouncementRead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementRead::getAnnouncementId, id)
                .eq(AnnouncementRead::getUserId, userId);
        boolean isRead = announcementReadMapper.selectCount(wrapper) > 0;

        return convertToVO(announcement, isRead);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id, Long userId) {
        // 检查是否已读
        LambdaQueryWrapper<AnnouncementRead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnnouncementRead::getAnnouncementId, id)
                .eq(AnnouncementRead::getUserId, userId);
        Long count = announcementReadMapper.selectCount(wrapper);

        if (count == 0) {
            AnnouncementRead read = new AnnouncementRead();
            read.setAnnouncementId(id);
            read.setUserId(userId);
            read.setReadTime(LocalDateTime.now());
            announcementReadMapper.insert(read);

            log.debug("公告标记已读: announcementId={}, userId={}", id, userId);
        }
    }

    @Override
    public Long getUnreadCount(Long userId, Long tenantId) {
        // 查询已发布的公告
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getTenantId, tenantId)
                .eq(Announcement::getStatus, AnnouncementStatus.PUBLISHED.getCode());
        Long totalCount = announcementMapper.selectCount(wrapper);

        // 查询已读的公告
        LambdaQueryWrapper<AnnouncementRead> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.eq(AnnouncementRead::getUserId, userId);
        Long readCount = announcementReadMapper.selectCount(readWrapper);

        return totalCount - readCount;
    }

    // ==================== 私有方法 ====================

    /**
     * 实体转VO
     */
    private AnnouncementVO convertToVO(Announcement announcement, boolean isRead) {
        AnnouncementVO vo = new AnnouncementVO();
        BeanUtils.copyProperties(announcement, vo);

        // 设置类型描述
        vo.setTypeDesc(AnnouncementType.fromCode(announcement.getType()).getDescription());

        // 设置状态描述
        vo.setStatusDesc(AnnouncementStatus.fromCode(announcement.getStatus()).getDescription());

        // 设置已读状态
        vo.setIsRead(isRead);

        return vo;
    }
}

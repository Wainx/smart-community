package com.community.module.repair.lock;

import com.community.common.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 报修工单分布式锁
 * <p>
 * 使用 Redis SETNX 实现，防止并发抢单
 *
 * @author community
 */
@Slf4j
@Component
public class RepairDistributedLock {

    private final StringRedisTemplate redisTemplate;

    /** 锁过期时间（秒） */
    private static final long LOCK_EXPIRE_SECONDS = 30;

    public RepairDistributedLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 获取工单锁
     *
     * @param orderId  工单ID
     * @param workerId 物业人员ID
     * @return 是否获取成功
     */
    public boolean tryLock(Long orderId, Long workerId) {
        String key = Constants.REDIS_REPAIR_LOCK_PREFIX + orderId;
        String value = String.valueOf(workerId);

        try {
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(key, value, LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);

            boolean locked = Boolean.TRUE.equals(success);
            if (locked) {
                log.debug("获取工单锁成功: orderId={}, workerId={}", orderId, workerId);
            } else {
                log.warn("获取工单锁失败，工单已被锁定: orderId={}", orderId);
            }
            return locked;
        } catch (Exception e) {
            log.error("获取工单锁异常: orderId={}, error={}", orderId, e.getMessage());
            return false;
        }
    }

    /**
     * 释放工单锁
     *
     * @param orderId  工单ID
     * @param workerId 物业人员ID
     */
    public void unlock(Long orderId, Long workerId) {
        String key = Constants.REDIS_REPAIR_LOCK_PREFIX + orderId;
        String value = String.valueOf(workerId);

        try {
            // 只有锁的持有者才能释放
            String currentValue = redisTemplate.opsForValue().get(key);
            if (value.equals(currentValue)) {
                redisTemplate.delete(key);
                log.debug("释放工单锁成功: orderId={}, workerId={}", orderId, workerId);
            }
        } catch (Exception e) {
            log.error("释放工单锁异常: orderId={}, error={}", orderId, e.getMessage());
        }
    }

    /**
     * 检查工单是否被锁定
     *
     * @param orderId 工单ID
     * @return 是否被锁定
     */
    public boolean isLocked(Long orderId) {
        String key = Constants.REDIS_REPAIR_LOCK_PREFIX + orderId;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("检查工单锁异常: orderId={}, error={}", orderId, e.getMessage());
            return false;
        }
    }
}

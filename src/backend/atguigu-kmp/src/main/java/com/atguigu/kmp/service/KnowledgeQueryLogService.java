package com.atguigu.kmp.service;

import java.time.LocalDateTime;
import java.util.List;

import com.atguigu.kmp.entity.KnowledgeQueryLog;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * 直接知识查询日志表 服务类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
public interface KnowledgeQueryLogService extends IService<KnowledgeQueryLog> {
    /** 读取截止时间前仍待检测且具有改写问题和知识单元的日志。 */
    List<KnowledgeQueryLog> findPendingQuestions(LocalDateTime rangeEndTime);
}

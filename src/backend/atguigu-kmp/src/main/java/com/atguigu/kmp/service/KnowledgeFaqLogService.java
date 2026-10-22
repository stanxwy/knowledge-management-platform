package com.atguigu.kmp.service;

import java.time.LocalDateTime;

import com.atguigu.kmp.entity.KnowledgeFaqLog;
import com.baomidou.mybatisplus.spring.service.IService;

/**
 * <p>
 * FAQ成功访问日志表 服务类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
public interface KnowledgeFaqLogService extends IService<KnowledgeFaqLog> {

    void enqueueKnowledgeFaqLog(String requestId, Long userId, Long id, Long knowledgeUnitId, LocalDateTime now);

}

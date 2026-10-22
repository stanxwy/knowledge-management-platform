package com.atguigu.kmp.service.impl;

import com.atguigu.kmp.entity.KnowledgeQuerySession;
import com.atguigu.kmp.mapper.KnowledgeQuerySessionMapper;
import com.atguigu.kmp.service.KnowledgeQuerySessionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 知识查询会话索引表 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
@Service
@Slf4j 
public class KnowledgeQuerySessionServiceImpl extends ServiceImpl<KnowledgeQuerySessionMapper, KnowledgeQuerySession> implements KnowledgeQuerySessionService {

    @Override
    public IPage<KnowledgeQuerySession> pageSessions(
            Page<KnowledgeQuerySession> page, String sessionTitle, Long userId
    )
    {
        log.info("开始分页查询知识会话，userId={}，sessionTitle={}", userId, sessionTitle == null);

        LambdaQueryWrapper<KnowledgeQuerySession> wrapper =
                new LambdaQueryWrapper<KnowledgeQuerySession>()
                        .eq(KnowledgeQuerySession::getCreateUserId, userId)
                        .like(sessionTitle != null, KnowledgeQuerySession::getSessionTitle, sessionTitle)
                        .orderByDesc(KnowledgeQuerySession::getCreateTime)
                        .orderByDesc(KnowledgeQuerySession::getId);
        IPage<KnowledgeQuerySession> result = page(page, wrapper);
        return result;
    }
}

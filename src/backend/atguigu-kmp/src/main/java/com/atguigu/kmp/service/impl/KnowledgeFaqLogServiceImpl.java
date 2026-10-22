package com.atguigu.kmp.service.impl;

import com.atguigu.kmp.entity.KnowledgeFaqLog;
import com.atguigu.kmp.mapper.KnowledgeFaqLogMapper;
import com.atguigu.kmp.service.KnowledgeFaqLogService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

/**
 * <p>
 * FAQ成功访问日志表 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
@Service
public class KnowledgeFaqLogServiceImpl extends ServiceImpl<KnowledgeFaqLogMapper, KnowledgeFaqLog> implements KnowledgeFaqLogService {

    @Override
    public void enqueueKnowledgeFaqLog(String requestId, Long userId, Long id, Long knowledgeUnitId,
            LocalDateTime now) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'enqueueKnowledgeFaqLog'");
    }

}

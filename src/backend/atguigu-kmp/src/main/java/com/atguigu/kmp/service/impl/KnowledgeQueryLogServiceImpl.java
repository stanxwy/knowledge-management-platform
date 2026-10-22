package com.atguigu.kmp.service.impl;

import com.atguigu.kmp.constant.KnowledgeQuestionClusterCheckConstants;
import com.atguigu.kmp.entity.KnowledgeQueryLog;
import com.atguigu.kmp.mapper.KnowledgeQueryLogMapper;
import com.atguigu.kmp.service.KnowledgeQueryLogService;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * <p>
 * 直接知识查询日志表 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
@Service
@Slf4j 
public class KnowledgeQueryLogServiceImpl extends ServiceImpl<KnowledgeQueryLogMapper, KnowledgeQueryLog> implements KnowledgeQueryLogService {
    @Override
    public List<KnowledgeQueryLog> findPendingQuestions(LocalDateTime rangeEndTime)
    {
        log.debug("开始读取待检测问题，rangeEnd={}", rangeEndTime);
        List<KnowledgeQueryLog> questions = lambdaQuery()
                .lt(KnowledgeQueryLog::getRequestStartTime, rangeEndTime)
                .eq(KnowledgeQueryLog::getClusterCheckStatus,
                        KnowledgeQuestionClusterCheckConstants.CHECK_PENDING)
                .apply("CHAR_LENGTH(TRIM(rewirtten_query)) > 0")
                .apply("JSON_LENGTH(item_names) > 0")
                .orderByAsc(KnowledgeQueryLog::getRequestStartTime,
                        KnowledgeQueryLog::getId)
                .list();
        log.debug("待检测问题读取完成，count={}", questions.size());
        return questions;
    }
}

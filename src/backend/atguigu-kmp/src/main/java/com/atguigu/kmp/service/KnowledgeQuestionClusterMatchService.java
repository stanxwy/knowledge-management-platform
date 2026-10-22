package com.atguigu.kmp.service;

import com.atguigu.kmp.entity.KnowledgeQueryLog;

public interface KnowledgeQuestionClusterMatchService {
    int matchQuestion(Long id, KnowledgeQueryLog question, Long operatorUserId);
}

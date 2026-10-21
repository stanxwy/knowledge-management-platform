package com.atguigu.kmp.service.impl;

import com.atguigu.kmp.entity.KnowledgeImportTask;
import com.atguigu.kmp.mapper.KnowledgeImportTaskMapper;
import com.atguigu.kmp.service.KnowledgeImportTaskService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.ISysUserService;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 知识导入任务表 服务实现类
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
@Service
@Slf4j 
public class KnowledgeImportTaskServiceImpl extends ServiceImpl<KnowledgeImportTaskMapper, KnowledgeImportTask> implements KnowledgeImportTaskService {

    @Autowired
    private ISysUserService sysUserService;

    /**
     * {@inheritDoc}
     */
    @Override
    public IPage<KnowledgeImportTask> pageImportTasks(Page<KnowledgeImportTask> page) {
        log.info("开始查询知识导入任务");
        LambdaQueryWrapper<KnowledgeImportTask> wrapper = new LambdaQueryWrapper<KnowledgeImportTask>()
                .orderByDesc(KnowledgeImportTask::getCreateTime)
                .orderByDesc(KnowledgeImportTask::getId);

        //执行查询
        IPage<KnowledgeImportTask> result = this.page(page, wrapper);

        //补充用户昵称
        this.fillCreateUserNames(result.getRecords());
        return result;
    }

    /**
     * 批量补充当前页创建人名称，避免同一用户被重复查询。
     */
    private void fillCreateUserNames(List<KnowledgeImportTask> taskList) {
        Map<Long, String> userNameMap = new HashMap<>();
        for (KnowledgeImportTask task : taskList) {
            Long createUserId = task.getCreateUserId();
            if (!userNameMap.containsKey(createUserId)) {
                SysUser user = sysUserService.selectUserById(createUserId);
                userNameMap.put(createUserId, user.getNickName());
            }
            task.setCreateUserName(userNameMap.get(createUserId));
        }
    }
    
}

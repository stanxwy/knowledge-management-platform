package com.atguigu.kmp.service.impl;

import com.atguigu.kmp.constant.KnowledgeImportConstants;
import com.atguigu.kmp.entity.KnowledgeImportTask;
import com.atguigu.kmp.mapper.KnowledgeImportTaskMapper;
import com.atguigu.kmp.service.KnowledgeImportTaskService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.service.ISysUserService;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    
    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initImportTask(KnowledgeImportTask task, Long userId)
    {
        log.info("开始初始化知识导入任务");

        // 初始化接口只接受文件名和知识组，其余字段全部由平台重置，防止客户端越权赋值。
        // 这样做是在划安全边界：调用方可以说明“文件叫什么、放进哪个组”，但不能伪造任务 ID、处理状态、创建人和完成时间。
        LocalDateTime now = LocalDateTime.now();
        task.setId(null);
        task.setKnowledgeUnitId(null);
        task.setExternalTaskId(null);
        task.setTaskStatus(KnowledgeImportConstants.TASK_STATUS_PENDING);
        task.setTaskInfo(null);
        task.setFailureReason(null);
        task.setFinishTime(null);
        task.setDurationMs(null);
        task.setCreateUserId(userId);
        task.setCreateTime(now);
        task.setUpdateUserId(null);
        task.setUpdateTime(null);
        task.setIsDeleted(0);
        task.setCreateUserName(null);
        save(task);
        return task.getId();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeImportTask bindExternalTask(Long id, String externalTaskId, Long userId)
    {
        log.info("开始绑定外部知识导入任务，taskId={}，externalTaskId={}", id, externalTaskId);

        LocalDateTime now = LocalDateTime.now();
        boolean updated = lambdaUpdate()
                .eq(KnowledgeImportTask::getId, id)
                .eq(KnowledgeImportTask::getTaskStatus, KnowledgeImportConstants.TASK_STATUS_PENDING)
                .isNull(KnowledgeImportTask::getExternalTaskId)
                .set(KnowledgeImportTask::getExternalTaskId, externalTaskId)
                .set(KnowledgeImportTask::getTaskStatus, KnowledgeImportConstants.TASK_STATUS_PROCESSING)
                .set(KnowledgeImportTask::getUpdateUserId, userId)
                .set(KnowledgeImportTask::getUpdateTime, now)
                .update();
        if (!updated)
        {
            throw new ServiceException("当前状态不允许绑定外部任务");
        }
        return this.getById(id);
    }
}

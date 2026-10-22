package com.atguigu.kmp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.atguigu.kmp.entity.KnowledgeQuerySession;
import com.atguigu.kmp.service.KnowledgeQuerySessionService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;

/**
 * <p>
 * 知识查询会话索引表 前端控制器
 * </p>
 *
 * @author atguigu
 * @since 2026-10-20
 */
@RestController
@RequestMapping("/kmp/knowledgeQuerySession")
public class KnowledgeQuerySessionController extends BaseController {

    @Autowired
    private KnowledgeQuerySessionService knowledgeQuerySessionService;

    /**
     * 分页查询当前用户的知识查询会话。
     *
     * @param query 会话标题查询条件
     * @return 若依分页响应
     */
    @PreAuthorize("@ss.hasPermi('kmp:knowledgeQuery:query')")
    @GetMapping("/list")
    public TableDataInfo list(KnowledgeQuerySession query)
    {

        // 获取分页参数
        PageDomain pageDomain = TableSupport.buildPageRequest();
        // 获取当前页码
        int pageNum = pageDomain.getPageNum();
        // 获取每页大小
        int pageSize = pageDomain.getPageSize();

        // 创建分页对象
        Page<KnowledgeQuerySession> page = new Page<>(pageNum, pageSize);

        // 调用服务层方法进行分页查询
        IPage<KnowledgeQuerySession> result = knowledgeQuerySessionService.pageSessions(
                page, query.getSessionTitle(), this.getUserId()
        );

        // 创建响应对象
        TableDataInfo response = new TableDataInfo(result.getRecords(), result.getTotal());

        // 设置响应数据
        response.setCode(HttpStatus.SUCCESS);
        response.setMsg("查询成功");
        return response;
    }

    /**
     * 创建当前用户的知识查询会话。
     *
     * @param session 新会话标题
     * @return 创建结果及数据库生成的会话 ID
     */
    @PreAuthorize("@ss.hasPermi('kmp:knowledgeQuery:query')")
    @PostMapping
    public AjaxResult create(@Validated @RequestBody KnowledgeQuerySession session)
    {
        Long sessionId = knowledgeQuerySessionService.createSession(session, this.getUserId());
        return AjaxResult.success("创建会话成功", sessionId);
    }
}

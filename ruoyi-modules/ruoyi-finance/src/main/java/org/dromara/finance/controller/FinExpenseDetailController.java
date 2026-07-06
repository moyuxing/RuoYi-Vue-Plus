package org.dromara.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.dromara.finance.domain.bo.FinExpenseDetailBo;
import org.dromara.finance.domain.vo.FinExpenseDetailVo;
import org.dromara.finance.service.IFinExpenseDetailService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 财务数据明细Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/finance/expenseDetail")
public class FinExpenseDetailController extends BaseController {

    private final IFinExpenseDetailService detailService;

    /**
     * 分页查询财务明细
     */
    @SaCheckPermission("finance:expenseDetail:list")
    @GetMapping("/list")
    public R<PageResult<FinExpenseDetailVo>> list(FinExpenseDetailBo bo, PageQuery pageQuery) {
        return R.ok(detailService.queryPageList(bo, pageQuery));
    }

    /**
     * 获取单条明细
     */
    @SaCheckPermission("finance:expenseDetail:query")
    @GetMapping("/{detailId}")
    public R<FinExpenseDetailVo> getInfo(@PathVariable Long detailId) {
        return R.ok(detailService.queryById(detailId));
    }

    /**
     * 导出财务明细
     */
    @SaCheckPermission("finance:expenseDetail:export")
    @Log(title = "财务明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(FinExpenseDetailBo bo, HttpServletResponse response) {
        detailService.export(bo, response);
    }

}

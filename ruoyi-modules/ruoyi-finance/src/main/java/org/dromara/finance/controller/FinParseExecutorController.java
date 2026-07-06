package org.dromara.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.dromara.finance.service.IFinParseExecutorService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 费用解析执行Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/finance/parseRule")
public class FinParseExecutorController extends BaseController {

    private final IFinParseExecutorService executorService;

    /**
     * 按规则执行解析（全量）
     */
    @SaCheckPermission("finance:parseRule:execute")
    @Log(title = "执行解析", businessType = BusinessType.OTHER)
    @PostMapping("/execute/{ruleId}")
    public R<Integer> execute(@PathVariable Long ruleId) {
        int count = executorService.execute(ruleId);
        return R.ok("解析完成，共生成 " + count + " 条财务明细", count);
    }

    /**
     * 按规则+period执行解析
     */
    @SaCheckPermission("finance:parseRule:execute")
    @Log(title = "执行解析", businessType = BusinessType.OTHER)
    @PostMapping("/execute/{ruleId}/{period}")
    public R<Integer> executeByPeriod(@PathVariable Long ruleId, @PathVariable String period) {
        int count = executorService.executeByPeriod(ruleId, period);
        return R.ok("解析完成，共生成 " + count + " 条财务明细", count);
    }

}

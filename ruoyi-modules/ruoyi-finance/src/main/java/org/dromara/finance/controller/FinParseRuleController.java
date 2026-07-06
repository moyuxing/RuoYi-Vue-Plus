package org.dromara.finance.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.finance.domain.bo.FinParseRuleBo;
import org.dromara.finance.domain.vo.FinParseRuleVo;
import org.dromara.finance.service.IFinParseRuleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 费用解析规则Controller
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/finance/parseRule")
public class FinParseRuleController extends BaseController {

    private final IFinParseRuleService ruleService;

    /**
     * 查询解析规则列表
     */
    @SaCheckPermission("finance:parseRule:list")
    @GetMapping("/list")
    public R<List<FinParseRuleVo>> list(FinParseRuleBo bo) {
        return R.ok(ruleService.queryList(bo));
    }

    /**
     * 获取规则详情（含明细）
     */
    @SaCheckPermission("finance:parseRule:query")
    @GetMapping("/{ruleId}")
    public R<FinParseRuleVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long ruleId) {
        return R.ok(ruleService.queryById(ruleId));
    }

    /**
     * 新增规则
     */
    @SaCheckPermission("finance:parseRule:add")
    @Log(title = "解析规则", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody FinParseRuleBo bo) {
        return toAjax(ruleService.insertByBo(bo));
    }

    /**
     * 修改规则
     */
    @SaCheckPermission("finance:parseRule:edit")
    @Log(title = "解析规则", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody FinParseRuleBo bo) {
        return toAjax(ruleService.updateByBo(bo));
    }

    /**
     * 删除规则
     */
    @SaCheckPermission("finance:parseRule:remove")
    @Log(title = "解析规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ruleIds) {
        return toAjax(ruleService.deleteByIds(Arrays.asList(ruleIds)));
    }

}

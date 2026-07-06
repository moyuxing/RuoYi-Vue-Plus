package org.dromara.report.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.report.domain.bo.ReportDefinitionBo;
import org.dromara.report.domain.vo.ReportDefinitionVo;
import org.dromara.report.service.IReportDefinitionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/report/definition")
public class ReportDefinitionController extends BaseController {

    private final IReportDefinitionService definitionService;

    @SaCheckPermission("report:definition:list")
    @GetMapping("/list")
    public R<PageResult<ReportDefinitionVo>> list(ReportDefinitionBo bo, PageQuery pageQuery) {
        return R.ok(definitionService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("report:definition:query")
    @GetMapping("/{id}")
    public R<ReportDefinitionVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(definitionService.queryById(id));
    }

    @SaCheckPermission("report:definition:add")
    @Log(title = "报表定义", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ReportDefinitionBo bo) {
        return toAjax(definitionService.insertByBo(bo));
    }

    @SaCheckPermission("report:definition:edit")
    @Log(title = "报表定义", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ReportDefinitionBo bo) {
        return toAjax(definitionService.updateByBo(bo));
    }

    @SaCheckPermission("report:definition:remove")
    @Log(title = "报表定义", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(definitionService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

}
